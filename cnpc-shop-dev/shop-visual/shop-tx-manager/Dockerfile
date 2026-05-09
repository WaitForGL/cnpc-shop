FROM openjdk:8u212-jdk-stretch

MAINTAINER yangmingquan@cnpc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-tx-manager

WORKDIR /shop-tx-manager

EXPOSE 5004
EXPOSE 9998

ADD ./target/shop-tx-manager.jar ./

CMD sleep 5;java $JAVA_OPTS -jar shop-tx-manager.jar
