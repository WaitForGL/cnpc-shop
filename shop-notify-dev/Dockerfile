FROM 10.134.22.221/library/pig4cloud/java:8-jre

MAINTAINER yangmingquan@cnpc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-notify

WORKDIR /shop-notify

EXPOSE 6061

ADD ./shop-notify-biz/target/shop-notify-biz.jar ./

CMD sleep 5;java $JAVA_OPTS -jar shop-notify-biz.jar
