FROM 10.134.22.221/library/pig4cloud/java:8-jre

MAINTAINER yangmingquan@cnpc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-purchaseorder

WORKDIR /shop-purchaseorder

EXPOSE 6090

ADD shop-purchaseorder-biz/target/shop-purchaseorder-biz.jar ./

CMD sleep 5;java $JAVA_OPTS -jar shop-purchaseorder-biz.jar
