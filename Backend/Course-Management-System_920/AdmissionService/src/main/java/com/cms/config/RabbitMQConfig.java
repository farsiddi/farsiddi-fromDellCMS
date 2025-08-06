package com.cms.config;

import java.io.IOException;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
	
    @Value("${spring.rabbitmq.queue-name}")
	private String queueName;

    @Value("${spring.rabbitmq.host}")
	private String host;

    @Value("${spring.rabbitmq.port}")
	private int port;

    @Value("${spring.rabbitmq.username}")
	private String userName;

    @Value("${spring.rabbitmq.password}")
	private String password;

    @Value("${spring.rabbitmq.virtual-host}")
	private String virtualHost;

    @Bean
	public ConnectionFactory connectionFactory() throws IOException {
		CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
		connectionFactory.setHost(host);
		connectionFactory.setPort(port);
		connectionFactory.setUsername(userName);
		connectionFactory.setPassword(password);
		connectionFactory.setVirtualHost(virtualHost);
		return connectionFactory;
	}

	@Bean
	public Queue queue() {
		return new Queue(queueName, true);
	}
	
	

}
