package org.delcom.ifs25035springboottuturtoba.config;

import org.delcom.ifs25035springboottuturtoba.adapter.ai.OpenAiCompatibleClient;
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
import org.delcom.ifs25035springboottuturtoba.usecase.PadanUseCase;
import org.delcom.ifs25035springboottuturtoba.usecase.PartuturanUseCase;
import org.delcom.ifs25035springboottuturtoba.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Merakit use case dari repository. Use case sendiri tidak tahu apa-apa soal Spring. */
@Configuration
public class UseCaseConfig {

    @Bean
    AuthUseCase authUseCase(IUserRepository users) {
        return new AuthUseCase(users);
    }

    @Bean
    UserUseCase userUseCase(IUserRepository users) {
        return new UserUseCase(users);
    }

    @Bean
    PartuturanUseCase partuturanUseCase(IPartuturanRepository partuturan, IRulePartuturanRepository rule) {
        return new PartuturanUseCase(partuturan, rule);
    }

    @Bean
    PadanUseCase padanUseCase(IPadanRepository padan, ILlmClient llm) {
        return new PadanUseCase(padan, llm);
    }

    /** Klien AI. Alamat, kunci, dan model dibaca dari .env (OPENAI_ENDPOINT, OPENAI_KEY, OPENAI_MODEL). */
    @Bean
    ILlmClient llmClient(@Value("${ai.endpoint:}") String endpoint,
                         @Value("${ai.key:}") String key,
                         @Value("${ai.model:deepseek-v4-flash}") String model) {
        return new OpenAiCompatibleClient(endpoint, key, model);
    }

    @Bean
    ManungkunUseCase manungkunUseCase(ILlmClient llm, IMargaRepository marga, IRumpunRepository rumpun,
                                      ISilsilahRepository silsilah, IPartuturanRepository partuturan,
                                      IRulePartuturanRepository rule, IPadanRepository padan) {
        return new ManungkunUseCase(llm, marga, rumpun, silsilah, partuturan, rule, padan);
    }
}