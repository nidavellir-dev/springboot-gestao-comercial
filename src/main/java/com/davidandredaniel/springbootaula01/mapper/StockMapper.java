
package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.dto.StockResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Stock;

public class StockMapper {

    private StockMapper() {
    }

    public static StockResponseDTO paraResponseDTO(Stock stock) {

        return new StockResponseDTO(
                stock.getId(),
                stock.getProduto().getId(),
                stock.getProduto().getNome(),
                stock.getQuantidade_actual(),
                stock.getQuantidade_minima()
        );
    }
}
