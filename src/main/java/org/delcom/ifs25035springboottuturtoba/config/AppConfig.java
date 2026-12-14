package org.delcom.ifs25035springboottuturtoba.config;

import org.delcom.ifs25035springboottuturtoba.adapter.ai.OpenAiCompatibleClient;
import org.delcom.ifs25035springboottuturtoba.adapter.importer.DataImporter;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcMargaRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcPadanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcSilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.SchemaInitializer;
import org.delcom.ifs25035springboottuturtoba.adapter.storage.FileStorage;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.delcom.ifs25035springboottuturtoba.domain.service.ILlmClient;
import org.delcom.ifs25035springboottuturtoba.usecase.AuthUseCase;
import org.delcom.ifs25035springboottuturtoba.usecase.ManungkunUseCase;
import org.delcom.ifs25035springboottuturtoba.usecase.PartuturanUseCase;
import org.delcom.ifs25035springboottuturtoba.usecase.UserUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;

/** Tempat semua objek dirangkai (dependency injection). */
@Configuration
public class AppConfig implements WebMvcConfigurer {

    private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);

    private final String uploadDir;

    public AppConfig(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = uploadDir;
    }

    // Bean pertama: membuat semua tabel. Repository lain meminta IUserRepository
    // sebagai parameter supaya dijamin dibuat SETELAH tabel ada.
    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IMargaRepository margaRepository(DataSource dataSource, IUserRepository tabelSiap) {
        return new JdbcMargaRepository(dataSource);
    }

    @Bean
    public IRumpunRepository rumpunRepository(DataSource dataSource, IUserRepository tabelSiap) {
        return new JdbcRumpunRepository(dataSource);
    }

    @Bean
    public ISilsilahRepository silsilahRepository(DataSource dataSource, IUserRepository tabelSiap) {
        return new JdbcSilsilahRepository(dataSource);
    }

    @Bean
    public IPartuturanRepository partuturanRepository(DataSource dataSource, IUserRepository tabelSiap) {
        return new JdbcPartuturanRepository(dataSource);
    }

    @Bean
    public IRulePartuturanRepository rulePartuturanRepository(DataSource dataSource, IUserRepository tabelSiap) {
        return new JdbcRulePartuturanRepository(dataSource);
    }

    @Bean
    public IPadanRepository padanRepository(DataSource dataSource, IUserRepository tabelSiap) {
        return new JdbcPadanRepository(dataSource);
    }

    @Bean
    public DataImporter dataImporter(DataSource dataSource, IRumpunRepository rumpunRepo,
                                     IMargaRepository margaRepo, ISilsilahRepository silsilahRepo,
                                     IPartuturanRepository partuturanRepo,
                                     IRulePartuturanRepository ruleRepo, IPadanRepository padanRepo) {
        return new DataImporter(dataSource, rumpunRepo, margaRepo, silsilahRepo,
                partuturanRepo, ruleRepo, padanRepo);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public PartuturanUseCase partuturanUseCase(IPartuturanRepository partuturanRepo,
                                               IRulePartuturanRepository ruleRepo) {
        return new PartuturanUseCase(partuturanRepo, ruleRepo);
    }

    /** Klien AI. Alamat, kunci, dan model dibaca dari .env (OPENAI_ENDPOINT, OPENAI_KEY, OPENAI_MODEL). */
    @Bean
    public ILlmClient llmClient(@Value("${ai.endpoint:}") String endpoint,
                                @Value("${ai.key:}") String key,
                                @Value("${ai.model:deepseek-v4-flash}") String model) {
        return new OpenAiCompatibleClient(endpoint, key, model);
    }

    @Bean
    public ManungkunUseCase manungkunUseCase(ILlmClient llm, IMargaRepository margaRepo,
                                             IRumpunRepository rumpunRepo, ISilsilahRepository silsilahRepo,
                                             IPartuturanRepository partuturanRepo,
                                             IRulePartuturanRepository ruleRepo, IPadanRepository padanRepo) {
        return new ManungkunUseCase(llm, margaRepo, rumpunRepo, silsilahRepo,
                partuturanRepo, ruleRepo, padanRepo);
    }

    @Bean
    public FileStorage fileStorage() {
        return new FileStorage(uploadDir);
    }

    /** Membuat akun admin dari .env saat aplikasi start. */
    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username}") String rootUsername,
            @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    /** Mengisi data rumpun, marga, silsilah, partuturan, rule, dan padan dari CSV bila CSV berubah. */
    @Bean
    public ApplicationRunner imporDataTuturToba(DataImporter dataImporter) {
        return args -> dataImporter.imporJikaBerubah();
    }

    /** Mencatat di log apakah AI sudah siap dan dari mana kuncinya (kunci utuh tidak pernah ditulis). */
    @Bean
    public ApplicationRunner infoAi(ILlmClient llm,
                                    @Value("${ai.model:}") String model,
                                    @Value("${ai.endpoint:}") String endpoint,
                                    @Value("${ai.key:}") String key) {
        return args -> {
            LOG.info("Manungkun AI: {} (model={}, endpoint={})",
                    statusAi(llm.tersedia()), model, endpoint);
            LOG.info("Manungkun AI: kunci dari {} | panjang {} huruf | 4 huruf terakhir: {}",
                    asalKunci(System.getenv("OPENAI_KEY")), panjangKunci(key), ujungKunci(key));
        };
    }

    static String statusAi(boolean siap) {
        return siap ? "siap" : "BELUM DIATUR di .env";
    }

    /** Dari mana kunci berasal: variabel Windows menimpa .env, jadi perlu diberi tahu. */
    static String asalKunci(String nilaiVariabelOs) {
        return nilaiVariabelOs != null ? "VARIABEL WINDOWS (menimpa .env!)" : "file .env";
    }

    static int panjangKunci(String key) {
        return key == null ? 0 : key.trim().length();
    }

    /** Hanya 4 huruf terakhir yang boleh muncul di log. */
    static String ujungKunci(String key) {
        String k = key == null ? "" : key.trim();
        return k.length() >= 4 ? k.substring(k.length() - 4) : "(terlalu pendek)";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = fileStorage().getRoot().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}