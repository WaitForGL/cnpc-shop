FROM openjdk:8u212-jdk-stretch

MAINTAINER yangmingquan@cnpc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-monitor

WORKDIR /shop-monitor

EXPOSE 5001

ADD ./target/shop-monitor.jar ./

CMD sleep 5;java $JAVA_OPTS -jar shop-monitor.jar
