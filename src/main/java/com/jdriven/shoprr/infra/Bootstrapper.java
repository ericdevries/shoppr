package com.jdriven.shoprr.infra;

import com.jdriven.shoprr.domain.application.ProductApplicationService;
import com.jdriven.shoprr.domain.application.ProductQueryService;
import com.jdriven.shoprr.domain.application.command.CreateProductCommand;
import com.jdriven.shoprr.domain.application.command.CreateProductCommand.Attribute;
import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.repository.CategoryRepository;
import com.opencsv.CSVReaderBuilder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class Bootstrapper implements ApplicationRunner {

  private final ProductApplicationService productApplicationService;
  private final ProductQueryService productQueryService;
  private final CategoryRepository categoryRepository;

  public Bootstrapper(ProductApplicationService productApplicationService,
      ProductQueryService productQueryService,
      CategoryRepository categoryRepository) {
    this.productApplicationService = productApplicationService;
    this.productQueryService = productQueryService;
    this.categoryRepository = categoryRepository;
  }

  @Override
  public void run(@NonNull ApplicationArguments args) throws Exception {
    // if there is already data, don't load the CSV again.
    if (!productQueryService.findAll().isEmpty()) {
      return;
    }

    var reader = new BufferedReader(new InputStreamReader(
        Objects.requireNonNull(getClass().getResourceAsStream("/products.csv"))
    ));

    try (var csvReader = new CSVReaderBuilder(reader).withSkipLines(1).build()) {
      List<String[]> rows = new ArrayList<>();
      String[] row;
      while ((row = csvReader.readNext()) != null) {
        rows.add(row);
      }

      rows.stream()
          .map(r -> r[2])
          .distinct()
          .filter(name -> categoryRepository.findByName(name).isEmpty())
          .forEach(name -> categoryRepository.save(new Category(UUID.randomUUID(), name)));

      for (String[] r : rows) {
        productApplicationService.createProduct(
            new CreateProductCommand(r[0], new BigDecimal(r[1]), r[2], parseAttributes(r[3]))
        );
      }
    }
  }

  private List<Attribute> parseAttributes(String raw) {
    return Arrays.stream(raw.split(";"))
        .map(pair -> pair.split(":", 2))
        .filter(parts -> parts.length == 2)
        .map(parts -> new Attribute(parts[0].trim(), parts[1].trim()))
        .toList();
  }
}
