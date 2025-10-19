package com.thulesen.example.hateoas;

import org.instancio.Instancio;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Stream;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
public class Controller {
  public static final int PAGE_SIZE = 10;
  public static final int TOTAL_ELEMENTS = 100;
  private final ItemRepository itemRepository = new ItemRepository();

  @GetMapping(value = "/items", produces = "application/json")
  public PagedModel<Item> getItems(@RequestParam(defaultValue = "0") int page) {
    var nextLink = linkTo(methodOn(Controller.class).getItems(page + 1)).withRel("next");
    var prevLink =
        page > 0 ? linkTo(methodOn(Controller.class).getItems(page - 1)).withRel("prev") : null;

    var links = Stream.of(nextLink, prevLink).filter(Objects::nonNull).toList();

    return PagedModel.of(
        itemRepository.items(page * PAGE_SIZE),
        new PagedModel.PageMetadata(PAGE_SIZE, page, TOTAL_ELEMENTS),
        links);
  }

  record Item(Long id, String name) {}

  static class ItemRepository {
    Collection<Item> items = Instancio.ofList(Item.class).size(TOTAL_ELEMENTS).create();

    Collection<Item> items(int offset) {
      return items.stream().skip(offset).limit(PAGE_SIZE).toList();
    }
  }
}
