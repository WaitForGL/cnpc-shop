FROM 10.134.22.221/library/pig4cloud/java:8-jre

MAINTAINER yangmingquan@cnpc.com.cn

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /shop-upms

WORKDIR /shop-upms

EXPOSE 4000

ADD ./shop-upms/shop-upms-biz/target/shop-upms-biz.jar ./

CMD sleep 5;java $JAVA_OPTS -jar shop-upms-biz.jar
