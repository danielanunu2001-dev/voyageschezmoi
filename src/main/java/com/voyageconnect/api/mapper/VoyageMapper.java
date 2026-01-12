package com.voyageconnect.api.mapper;

import com.voyageconnect.api.dto.DestinationDto;
import com.voyageconnect.api.dto.VoyageDto;
import com.voyageconnect.voyage.Destination;
import com.voyageconnect.voyage.Voyage;
import org.springframework.stereotype.Component;

@Component
public class VoyageMapper {
    public VoyageDto toDto(Voyage v) {
        if (v == null) return null;
        VoyageDto dto = new VoyageDto();
        dto.setId(v.getId());
        dto.setTitle(v.getTitle());
        dto.setType(v.getType());
        dto.setPrice(v.getPrice());
        dto.setStartDate(v.getStartDate());
        dto.setEndDate(v.getEndDate());
        dto.setSeatsAvailable(v.getSeatsAvailable());
        Destination d = v.getDestination();
        if (d != null) {
            DestinationDto dd = new DestinationDto();
            dd.setId(d.getId());
            dd.setCity(d.getCity());
            dd.setCountry(d.getCountry());
            dto.setDestination(dd);
        }
        return dto;
    }
}
