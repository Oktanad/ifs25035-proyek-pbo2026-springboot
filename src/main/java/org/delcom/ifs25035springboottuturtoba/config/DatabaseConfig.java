package org.delcom.ifs25035springboottuturtoba.config;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.adapter.importer.DataImporter;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcMargaRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcPadanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcSilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.PersiapanData;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    @Bean
    IUserRepository userRepository(DataSource dataSource) {
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    IRumpunRepository rumpunRepository(DataSource dataSource) {
        return new JdbcRumpunRepository(dataSource);
    }

    @Bean
    IMargaRepository margaRepository(DataSource dataSource) {
        return new JdbcMargaRepository(dataSource);
    }

    @Bean
    ISilsilahRepository silsilahRepository(DataSource dataSource) {
        return new JdbcSilsilahRepository(dataSource);
    }

    @Bean
    IPartuturanRepository partuturanRepository(DataSource dataSource) {
        return new JdbcPartuturanRepository(dataSource);
    }

    @Bean
    IRulePartuturanRepository rulePartuturanRepository(DataSource dataSource) {
        return new JdbcRulePartuturanRepository(dataSource);
    }

    @Bean
    IPadanRepository padanRepository(DataSource dataSource) {
        return new JdbcPadanRepository(dataSource);
    }

    @Bean
    DataImporter dataImporter(DataSource dataSource, IRumpunRepository rumpun, IMargaRepository marga,
                              ISilsilahRepository silsilah, IPartuturanRepository partuturan,
                              IRulePartuturanRepository rule, IPadanRepository padan) {
        return new DataImporter(dataSource, rumpun, marga, silsilah, partuturan, rule, padan);
    }

    @Bean
    ApplicationRunner persiapanData(DataSource dataSource, DataImporter importer, IUserRepository users,
                                    @Value("${app.root-username}") String usernameAdmin,
                                    @Value("${app.root-password}") String sandiAdmin) {
        return args -> PersiapanData.jalankan(dataSource, importer, users, usernameAdmin, sandiAdmin);
    }
}