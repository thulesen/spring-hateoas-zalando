package com.thulesen.example.hateoas;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.Links;

import java.io.IOException;
import java.util.stream.Collectors;

public class LinksSerializer extends StdSerializer<Links> {
  public LinksSerializer() {
    super(Links.class);
  }

  @Override
  public void serialize(Links value, JsonGenerator gen, SerializerProvider provider)
      throws IOException {
    for (var entry : value.stream().collect(Collectors.groupingBy(Link::getRel)).entrySet()) {
      var rel = entry.getKey().value();
      var links = entry.getValue();

      gen.writeFieldName(rel);
      if (links.size() > 1) {
        gen.writeStartArray();
      }
      if (links.stream().allMatch(LinksSerializer::isSimple)) {
        for (var link : links) {
          gen.writeString(link.getHref());
        }
      } else {
        for (var link : links) {
          gen.writePOJO(link);
        }
      }
      if (links.size() > 1) {
        gen.writeEndArray();
      }
    }
  }

  @Override
  public boolean isUnwrappingSerializer() {
    return true;
  }

  private static boolean isSimple(Link link) {
    return link.getHreflang() == null
        && link.getMedia() == null
        && link.getTitle() == null
        && link.getType() == null
        && link.getDeprecation() == null
        && link.getProfile() == null
        && link.getName() == null;
  }
}
