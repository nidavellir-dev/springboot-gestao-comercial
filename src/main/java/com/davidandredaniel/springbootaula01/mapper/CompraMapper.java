
package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.dto.CompraResponseDTO;
import com.davidandredaniel.springbootaula01.dto.ItemCompraResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Compra;

import java.util.List;

public class CompraMapper {

    private CompraMapper() {
    }

    public static CompraResponseDTO paraResponseDTO(Compra compra) {

        List<ItemCompraResponseDTO> itensDTO = compra.getItens()
                .stream()
                .map(item -> new ItemCompraResponseDTO(
                        item.getId(),
                        item.getProduto().getId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .toList();

        return new CompraResponseDTO(
                compra.getId(),
                compra.getValorTotal(),
                compra.getDataCompra(),
                itensDTO
        );
    }
}
