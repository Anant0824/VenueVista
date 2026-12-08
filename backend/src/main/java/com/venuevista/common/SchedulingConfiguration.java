package com.venuevista.common;

import com.venuevista.booking.HoldProperties;
import com.venuevista.payment.PaymentProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties({HoldProperties.class, PaymentProperties.class})
public class SchedulingConfiguration {
}
