FROM openjdk:8u212-jdk-stretch

MAINTAINER yangmingquan@cnpc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-daemon-elastic-job

WORKDIR /shop-daemon-elastic-job

EXPOSE 5002

ADD ./target/shop-daemon-elastic-job.jar ./

CMD sleep 120;java $JAVA_OPTS -jar shop-daemon-elastic-job.jar
