package starsoverme.config.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitmqConfig {

    public static final String MAIL_EXCHANGE = "mail_exchange";
    public static final String MAIL_QUEUE = "mail_queue";
    public static final String MAIL_ROUTING_KEY = "mail_routing_key";

    public static final String DLX = "mail_dlx";
    public static final String DLQ = "mail_dlq";

    @Bean
    public DirectExchange mainExchange() {
        return new DirectExchange(MAIL_EXCHANGE);
    }

    @Bean
    public Queue mailQueue() {
        return QueueBuilder
                .durable(MAIL_QUEUE)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(MAIL_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding mailBinding() {
        return BindingBuilder
                .bind(mailQueue())
                .to(mainExchange())
                .with(MAIL_ROUTING_KEY);
    }


    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder
                .durable(DLQ)
                .build();
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder
                .bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(MAIL_ROUTING_KEY);
    }

    @Bean
    MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
