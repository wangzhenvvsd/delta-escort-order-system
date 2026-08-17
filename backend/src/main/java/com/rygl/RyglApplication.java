package com.rygl;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@SpringBootApplication
@MapperScan("com.rygl.mapper")
public class RyglApplication {

    private static final Logger log = LoggerFactory.getLogger(RyglApplication.class);

    @Value("${server.port:8080}")
    private int port;

    public static void main(String[] args) {
        SpringApplication.run(RyglApplication.class, args);
    }

    @Bean
    public CommandLineRunner startupLog() {
        return args -> {
            String localIp = getLocalHostIp();
            log.info("========================================");
            log.info("  服务启动成功！");
            log.info("  本机 IP  : {}", localIp);
            log.info("  服务端口  : {}", port);
            log.info("  访问地址  : http://{}:{}/", localIp, port);
            log.info("========================================");
        };
    }

    /**
     * 获取本机局域网 IP（优先取非回环、非虚拟的 IPv4 地址）
     */
    private static String getLocalHostIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) continue;
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("获取本机 IP 失败: {}", e.getMessage());
        }
        return "127.0.0.1";
    }
}
