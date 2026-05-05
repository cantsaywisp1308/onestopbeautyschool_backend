package com.example.OneStopBeautySchoolProject.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseMigrationRunner {

    @Bean
    public CommandLineRunner migrateDatabase(JdbcTemplate jdbc) {
        return args -> {
            System.out.println("Running database migrations for old lesson columns...");
            try { jdbc.execute("ALTER TABLE lesson DROP COLUMN order_index"); } catch (Exception e) {}
            try { jdbc.execute("ALTER TABLE lesson DROP COLUMN course_id"); } catch (Exception e) {}
            try { jdbc.execute("ALTER TABLE lesson DROP COLUMN video_url"); } catch (Exception e) {}
            try { jdbc.execute("ALTER TABLE lesson DROP COLUMN text_content"); } catch (Exception e) {}
            
            try { jdbc.execute("ALTER TABLE topic DROP COLUMN lesson_id"); } catch (Exception e) {}
            System.out.println("Database migrations complete.");
        };
    }
}
