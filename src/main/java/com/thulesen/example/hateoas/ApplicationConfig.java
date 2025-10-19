package com.thulesen.example.hateoas;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.*;
import org.springframework.hateoas.config.HypermediaMappingInformation;
import org.springframework.http.MediaType;

import java.util.*;

@Configuration
public class ApplicationConfig {
  @Bean
  HypermediaMappingInformation hypermediaMappingInformation() {
    return new HypermediaMappingInformation() {
      @Override
      public List<MediaType> getMediaTypes() {
        return List.of(MediaType.APPLICATION_JSON);
      }

      @Override
      public ObjectMapper configureObjectMapper(ObjectMapper mapper) {
        return HypermediaMappingInformation.super
            .configureObjectMapper(mapper)
            .addMixIn(RepresentationModel.class, RepresentationModelMixin.class);
      }
    };
  }

  abstract static class RepresentationModelMixin<T extends RepresentationModel<? extends T>>
      extends RepresentationModel<T> {
    @Override
    @JsonUnwrapped
    @JsonSerialize(using = LinksSerializer.class)
    public abstract Links getLinks();
  }
}
