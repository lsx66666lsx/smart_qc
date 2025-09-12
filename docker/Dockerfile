FROM registry.mjoys.com/library/centos7-jre:8u351
MAINTAINER caoyan@mjoys.com

WORKDIR /app/duoduo/xxm_smart_qc
RUN chown -R 999:999 /app
COPY --chown=999:999 dependencies/ ./
COPY --chown=999:999 snapshot-dependencies/ ./
COPY --chown=999:999 spring-boot-loader/ ./
COPY --chown=999:999 application-max-layer/ ./
COPY --chown=999:999 application/ ./
COPY --chown=999:999 config ./config

ENV JVM_OPTS="-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8 -Xss512K -XX:+UseG1GC -XX:MaxGCPauseMillis=20 -XX:GCPauseIntervalMillis=200 -XX:MetaspaceSize=512m -XX:MaxMetaspaceSize=1024m -XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap -Djava.ext.dirs=/usr/java/jdk/jre1.8.0_351/lib/ext:/app/duoduo/xxm_smart_qc/BOOT-INF/lib"

ENV JVM_RAM_OPTS="-Xms2048m -Xmx2048m"

ENV JAVA_OPTS="-Dserver.port=8071 -Dspring.config.additional-location=file:/app/duoduo/xxm_smart_qc/config/ -Dspring.profiles.active=k3s"

ENTRYPOINT ["sh","-c","java $JAVA_OPTS $JVM_RAM_OPTS $JVM_OPTS org.springframework.boot.loader.JarLauncher"]

