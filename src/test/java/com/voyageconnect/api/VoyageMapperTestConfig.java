package com.voyageconnect.api;

import com.voyageconnect.api.dto.VoyageDto;
import com.voyageconnect.api.mapper.VoyageMapper;
import com.voyageconnect.voyage.Voyage;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VoyageMapperTestConfig {
    @Bean
    public VoyageMapper voyageMapper() {
        return new VoyageMapper() {
            @Override
            public VoyageDto toDto(Voyage v) {
                VoyageDto d = new VoyageDto();
                d.setId(v.getId());
                d.setTitle(v.getTitle());
                d.setPrice(v.getPrice());
                d.setStartDate(v.getStartDate());
                d.setEndDate(v.getEndDate());
                return d;
            }
        };
    }
}
