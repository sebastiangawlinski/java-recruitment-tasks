package pl.recruitment.devicetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@SpringBootApplication
public class DeviceTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeviceTrackerApplication.class, args);
    }

    /** Zegar jako bean – w testach można podstawić stały czas. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
