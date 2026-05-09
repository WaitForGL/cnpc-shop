FROM openjdk:8u212-jdk-stretch

MAINTAINER yangmingquan@cpmc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-gateway

WORKDIR /shop-gateway

EXPOSE 9999

ADD ./target/shop-gateway.jar ./

CMD sleep 5;java $JAVA_OPTS -jar shop-gateway.jar
