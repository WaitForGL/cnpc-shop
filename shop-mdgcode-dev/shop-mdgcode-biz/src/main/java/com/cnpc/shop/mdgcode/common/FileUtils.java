package com.cnpc.shop.mdgcode.common;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @Author Created By wang yang yang
 * @Description 文件操作工具类
 *  基于commons.io下的FileUtils扩展
 * @Date Created in 2020/12/7 14:44
 * @Modified By
 */
public class FileUtils extends org.apache.commons.io.FileUtils {

    /**
     * buffer size used for reading and writing
     * 用于读写的缓冲区大小
     * 一般在tcp或者udp上进行传输数据，当数据比较大的时候，都进行分段传输，例如以1024为一个包进行传输。
     * <p>
     * TcpClient.ReceiveBufferSize 属性默认是 8192 ,如果返回的流数据大于这个值，将接收不到完整数据
     */
    private static final int BUFFER_SIZE = 8192;

    /**
     * 请求头key 用户代理工具
     * User-Agent会告诉网站服务器，访问者是通过什么工具来请求的
     */
    private static final String USER_AGENT = "USER-AGENT";
    /**
     * Content-disposition 是 MIME 协议的扩展，MIME 协议指示 MIME 用户代理如何显示附加的文件。
     * Content-disposition其实可以控制用户请求所得的内容存为一个文件的时候提供一个默认的文件名，
     * 文件直接在浏览器上显示或者在访问时弹出文件下载对话框。
     */
    private static final String CONTENT_DISPOSITION = "Content-Disposition";

    /**
     * 附件下载 头信息文件名前缀 用于拼接
     */
    private static final String HEADER_FILE_NAME_PREFIX = "attachment; filename=";

    /**
     * 协议内容体大小,此处用于设置文件大小
     */
    private static final String CONTENT_LENGTH = "Content-Length";
    /**
     * 火狐浏览器标记
     */
    private static final String BROWSER_FIREFOX = "FIREFOX";

    /**
     * 判断文件是否存在
     *
     * @param file 文件
     * @return 若文件存在则返回true 否则返回false
     */
    public static boolean isExists(File file) {
        return file != null && file.exists();
    }

    /**
     *  单个sheet页导出
     */
    @SneakyThrows
    public static void writeExcel(HttpServletRequest req, HttpServletResponse resp, List<?> data, String fileName, String sheetName, Class<?> clazz) {
        EasyExcelFactory.write(initDownload(req, resp, fileName), clazz)
                .excelType(ExcelTypeEnum.XLSX).sheet(sheetName)
                .registerWriteHandler(getCellStyle()).doWrite(data);
    }

    /**
     * 设置样式
     */
    private static HorizontalCellStyleStrategy getCellStyle(){
        //表头样式
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        //设置表头居中对齐
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        //内容样式
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        //设置内容靠左对齐
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        return new HorizontalCellStyleStrategy(headWriteCellStyle,contentWriteCellStyle);
    }

    /**
     * 初始化响应文件下载配置
     * 弹出下载对话(以附件形式打开文件流)
     *
     * @param request  请求实体
     * @param response 响应实体
     * @param fileName 文件名称
     * @return
     * @throws IOException
     */
    public static OutputStream initDownload(HttpServletRequest request, HttpServletResponse response, String fileName) throws IOException {
        /**
         * 获取请求头 USER-AGENT
         *  User-Agent会告诉网站服务器，访问者是通过什么工具来请求的
         *  此处为做兼容区分浏览器
         */
        String agent = request.getHeader(USER_AGENT);
        //判断是否火狐浏览器
        if (StringUtils.isNotEmpty(agent) && agent.toUpperCase().contains(BROWSER_FIREFOX)) {
            //处理编码问题,防止附件名乱码情况
            String encoding = new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
            //设置文件下载头信息
            response.setHeader(CONTENT_DISPOSITION, HEADER_FILE_NAME_PREFIX + encoding);
        } else {
            //设置文件下载头信息
            response.setHeader(CONTENT_DISPOSITION, HEADER_FILE_NAME_PREFIX + toUtf8String(fileName));
        }
        return response.getOutputStream();
    }

    /**
     * 输出文件
     * 将文件输出到指定的输出流中
     *
     * @param file   源文件 必须为存在且有效的文件
     * @param stream 输出流
     * @throws IOException
     */
    public static void outputFile(File file, OutputStream stream) throws IOException {
        //缓冲输入流
        BufferedInputStream bis = null;
        //缓冲输出流
        BufferedOutputStream bos = null;
        //开始存储字节的偏移量
        int bytesRead = 0;
        //缓冲数据容器 并设置缓冲区大小
        byte[] buffer = new byte[BUFFER_SIZE];
        try {
            //包装输入流 开启文件通道
            bis = new BufferedInputStream(new FileInputStream(file));
            //包装输入流 开启文件输入通道
            bos = new BufferedOutputStream(stream);
            //执行读写操作
            while ((bytesRead = bis.read(buffer, 0, BUFFER_SIZE)) != -1) {
                //写入
                bos.write(buffer, 0, bytesRead);
            }
            //刷新缓冲输出流
            bos.flush();
        } finally {
            //释放资源
            close(bis, bos);
        }
    }

    /**
     * 输出文件
     * 将文件输出到指定的输出流中
     *
     * @param inputStream   源文件输入流
     * @param stream 输出流
     * @throws IOException
     */
    public static void outputFile(InputStream inputStream, OutputStream stream) throws IOException {
        //缓冲输入流
        BufferedInputStream bis = null;
        //缓冲输出流
        BufferedOutputStream bos = null;
        //开始存储字节的偏移量
        int bytesRead = 0;
        //缓冲数据容器 并设置缓冲区大小
        byte[] buffer = new byte[BUFFER_SIZE];
        try {
            //包装输入流 开启文件通道
            bis = new BufferedInputStream(inputStream);
            //包装输入流 开启文件输入通道
            bos = new BufferedOutputStream(stream);
            //执行读写操作
            while ((bytesRead = bis.read(buffer, 0, BUFFER_SIZE)) != -1) {
                //写入
                bos.write(buffer, 0, bytesRead);
            }
            //刷新缓冲输出流
            bos.flush();
        } finally {
            //释放资源
            close(bis, bos);
        }
    }

    /**
     * 弹出下载对话框(以附件形式打开文件流)
     *
     * @param file     输出文件
     * @param fileName 文件名
     * @param request  请求实体
     * @param response 响应实体
     * @throws IOException
     */
    public static void downloadFile(File file, String fileName, HttpServletRequest request, HttpServletResponse response) throws IOException {
        //初始化文件下载配置
        OutputStream stream = initDownload(request, response, fileName);
        //校验文件是否存在
        if (isExists(file)) {
            //添加头信息 文件大小
            response.addHeader(CONTENT_LENGTH, String.valueOf(file.length()));
        }
        //响应文件
        outputFile(file, stream);
    }

    /**
     * 弹出下载对话框(以附件形式打开文件流)
     *
     * @param inputStream     输出文件
     * @param fileName 文件名
     * @param request  请求实体
     * @param response 响应实体
     * @throws IOException
     */
    public static void downloadFile(InputStream inputStream, String fileName, HttpServletRequest request, HttpServletResponse response) throws IOException {
        //初始化文件下载配置
        OutputStream stream = initDownload(request, response, fileName);
        //响应文件
        outputFile(inputStream, stream);
    }

    /**
     * 转码
     *
     * @param s
     * @return
     */
    private static String toUtf8String(String s) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0 && c <= 255) {
                sb.append(c);
            } else {
                byte[] b;
                try {
                    b = Character.toString(c).getBytes(StandardCharsets.UTF_8);
                } catch (Exception ex) {
                    b = new byte[0];
                }
                for (int j = 0; j < b.length; j++) {
                    int k = b[j];
                    if (k < 0) {
                        k += 256;
                    }
                    sb.append("%" + Integer.toHexString(k).toUpperCase());
                }
            }
        }
        return sb.toString();
    }

    /**
     * 释放资源
     *
     * @param is 输入流
     * @param os 输出流
     */
    public static void close(InputStream is, OutputStream os) {
        if (is != null) {
            try {
                is.close();
            } catch (IOException e) {
            }
        }
        if (os != null) {
            try {
                os.close();
            } catch (IOException e) {
            }
        }
    }

    /**
     * 获取读取classpath资源流
     * @param resouce
     * @return
     */
    public static InputStream getResourceAsStream(String resouce) {
        //获取类加载器
        ClassLoader cl = FileUtils.class.getClassLoader();
        //非空校验
        if (cl != null) {
            return cl.getResourceAsStream(resouce);
        } else {
            //使用系统类加载器获取资源流
            return ClassLoader.getSystemResourceAsStream(resouce);
        }
    }

    /**
     * 获取文件后缀名
     *
     * @param file 上传的文件 {@link MultipartFile}
     * @return
     */
    public static String getSuffix(MultipartFile file) {
        //非空校验
        if (file == null) {
            return null;
        }
        //获取文件名
        String fileName = file.getOriginalFilename();
        //使用字符串截取,获取文件后缀
        return fileName.substring(fileName.lastIndexOf("."));
    }
}
