package com.utum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author utum
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class Application
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(com.utum.Application.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  优勘服务启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "        __                 \n" +
                " __ ___/  |_ __ __  _____  \n" +
                "|  |  \\   __\\  |  \\/     \\ \n" +
                "|  |  /|  | |  |  /  Y Y  \\\n" +
                "|____/ |__| |____/|__|_|  /\n" +
                "                        \\/ ");


    }
}
