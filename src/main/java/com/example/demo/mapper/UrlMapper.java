package com.example.demo.mapper;

import com.example.demo.dto.UrlResposeDTO;
import com.example.demo.entity.Url;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UrlMapper {
    UrlResposeDTO urlToUrlDTO(Url url);
}
