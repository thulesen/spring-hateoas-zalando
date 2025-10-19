package com.thulesen.example.hateoas;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.config.HypermediaMappingInformation;
import org.springframework.test.json.JsonContent;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RepresentationModelSerializationTest {
  private static final Map<String, String> PAYLOAD = Map.of("key", "value");
  private static final Link SELF = Link.of("http://example.com").withMedia("application/json");
  private static final Link RELATED =
      Link.of("http://example.com", "related").withTitle("Example").withType("application/json");

  private final ObjectMapper objectMapper;

  RepresentationModelSerializationTest(
      @Autowired HypermediaMappingInformation hypermediaMappingInformation) {
    this.objectMapper = hypermediaMappingInformation.configureObjectMapper(new ObjectMapper());
  }

  @ParameterizedTest
  @MethodSource("payloads")
  void entityModel_serializes_with_top_level_links(Object payload) throws Exception {
    var model = EntityModel.of(payload, List.of(SELF));
    var jsonContent = new JsonContent(objectMapper.writeValueAsString(model));
    assertThat(jsonContent).extractingPath("$.self.href").isEqualTo(SELF.getHref());
    assertThat(jsonContent).extractingPath("$.key").isEqualTo("value");
    assertThat(jsonContent).doesNotHavePath("$.content");
  }

  @ParameterizedTest
  @MethodSource("payloads")
  void collectionModel_serializes_with_top_level_links(Object payload) throws Exception {
    var model = CollectionModel.of(List.of(payload), List.of(SELF));
    var jsonContent = new JsonContent(objectMapper.writeValueAsString(model));
    assertThat(jsonContent).extractingPath("$.self.href").isEqualTo(SELF.getHref());
    assertThat(jsonContent).doesNotHavePath("$.key");
    assertThat(jsonContent).extractingPath("$.content").isEqualTo(List.of(PAYLOAD));
  }

  @Test
  void pagedModel_serializes_with_top_level_links() throws Exception {
    var nextLink = Link.of("http://example.com?page=3", "next").withName("Next page");
    var prevLink = Link.of("http://example.com?page=1", "prev");
    var model =
        PagedModel.of(
            payloads().toList(), new PagedModel.PageMetadata(3, 2, 10, 4), nextLink, prevLink);
    var jsonContent = new JsonContent(objectMapper.writeValueAsString(model));
    assertThat(jsonContent).extractingPath("$.page.size").isEqualTo(3);
    assertThat(jsonContent).extractingPath("$.page.totalElements").isEqualTo(10);
    assertThat(jsonContent).extractingPath("$.page.totalPages").isEqualTo(4);
    assertThat(jsonContent).extractingPath("$.page.number").isEqualTo(2);
    assertThat(jsonContent).extractingPath("$.next.href").isEqualTo(nextLink.getHref());
    assertThat(jsonContent).extractingPath("$.prev").isEqualTo(prevLink.getHref());
    assertThat(jsonContent).doesNotHavePath("$.key");
  }

  @Test
  void links_are_grouped_by_rel() throws Exception {
    var linkTwo = Link.of("http://another.com", "related");
    var expected = List.of(RELATED, linkTwo);
    var model = EntityModel.of(PAYLOAD, expected);
    var jsonContent = new JsonContent(objectMapper.writeValueAsString(model));
    assertThat(jsonContent)
        .extractingPath("$.related[*].href")
        .isEqualTo(expected.stream().map(Link::getHref).toList());
  }

  @Test
  void links_can_be_inserted_anywhere() throws Exception {
    var model = EntityModel.of(Map.of("content", EntityModel.of(PAYLOAD, SELF)), RELATED);
    var jsonContent = new JsonContent(objectMapper.writeValueAsString(model));
    assertThat(jsonContent).extractingPath("$.related.href").isEqualTo(RELATED.getHref());
    assertThat(jsonContent).extractingPath("$.content.self.href").isEqualTo(SELF.getHref());
  }

  static Stream<Object> payloads() {
    return Stream.of(PAYLOAD, new Pojo("value"), new RecordPojo("value"));
  }

  static class Pojo {
    public String key;

    public Pojo(String value) {
      this.key = value;
    }
  }

  record RecordPojo(String key) {}
}
