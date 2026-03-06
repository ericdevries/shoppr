package com.jdriven.shoprr.domain.port.out;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import java.util.List;

public interface ProductSearchPort {

  void index(ProductId productId);

  List<Product> search(String query);

}
