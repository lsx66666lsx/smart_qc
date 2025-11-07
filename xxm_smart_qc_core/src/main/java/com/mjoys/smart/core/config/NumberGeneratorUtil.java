package com.mjoys.smart.core.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskService;
import jakarta.annotation.Resource;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

@Component
public class NumberGeneratorUtil {

    @Autowired
    private RedissonClient redissonClient;

    @Resource
    private TaskService taskService;


    // 日期格式：年月日（用于Redis键的日期部分）
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    // 序号位数（不足补0）
    private static final int SEQUENCE_LENGTH = 6;

    // Redis键中前缀与日期的分隔符（避免键名冲突）
    private static final String KEY_SEPARATOR = ":counter:";
    // 批量生成的最大数量限制（避免序号溢出）
    private static final int MAX_BATCH_SIZE = 1000;

    /**
     * 生成单个唯一编号
     * @param sign 生成编号的前缀
     * @param countKeyPrefix 统计任务或任务明细的前缀
     * @return 格式：CSR+日期+序号（如CSR20250825000001）
     */
    public String generateSingle(String sign,String countKeyPrefix) {
        // 校验前缀
        validatePrefix(countKeyPrefix);
        
        // 生成Redis键和日期
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(DATE_FORMATTER);
        String counterKey = buildCountKey(countKeyPrefix, dateStr);
        
        // 原子递增并获取序号
        RAtomicLong atomicLong = redissonClient.getAtomicLong(counterKey);
        //判断redis中缓存数据是否存在
        if (atomicLong.get()==0){
            //从数据库获取当前创建任务的数量，并存储到redis中，设置过期时间（0点-当前时间）
            QueryWrapper<TaskEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("count(*)");
            queryWrapper.le("create_time", LocalDate.now().plusDays(1).atStartOfDay());
            queryWrapper.gt("create_time", LocalDate.now().atStartOfDay());
            long count = taskService.count(queryWrapper);
            //获取距0点的时间差
            long between = ChronoUnit.SECONDS.between(LocalDateTime.now(), LocalDate.now().plusDays(1).atStartOfDay());
            atomicLong.set(count);
            atomicLong.expire(between, TimeUnit.SECONDS);
        }
        long sequence = atomicLong.incrementAndGet();

        // 生成并返回编号
        return buildNumber(sign, dateStr, sequence);
    }

    /**
     * 批量生成连续编号（独立方法，专注于批量场景）
     * @param countKeyPrefix 统计前缀（如"task"）
     * @param batchSize 批量数量（1~100000）
     * @return 连续编号列表
     */
    public Long generateBatch(String countKeyPrefix, int batchSize) {
        // 校验参数
        validatePrefix(countKeyPrefix);
        validateBatchSize(batchSize);
        
        // 生成Redis键和日期
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(DATE_FORMATTER);
        String counterKey = buildCountKey(countKeyPrefix, dateStr);



        // 原子性批量获取序号范围
        RAtomicLong atomicLong = redissonClient.getAtomicLong(counterKey);
        //判断redis中缓存数据是否存在
        long end = atomicLong.addAndGet(batchSize); // 结束序号（包含）
        long start = end - batchSize + 1; // 起始序号（包含）
        return start;
    }




    /**
     * 校验前缀合法性
     */
    private void validatePrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("统计前缀不能为空");
        }
    }

    /**
     * 校验批量大小合法性
     */
    private void validateBatchSize(int batchSize) {
        if (batchSize <= 0 || batchSize > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("批量数量必须为正数且不超过" + MAX_BATCH_SIZE);
        }
    }

    /**
     * 构建Redis计数器键
     */
    private String buildCountKey(String prefix, String dateStr) {
        return prefix + KEY_SEPARATOR + dateStr;
    }

    /**
     * 构建单个编号
     */
    private String buildNumber(String prefix, String dateStr, long sequence) {
        String formattedSequence = String.format("%0" + SEQUENCE_LENGTH + "d", sequence);
        return prefix + dateStr + formattedSequence;
    }
}
