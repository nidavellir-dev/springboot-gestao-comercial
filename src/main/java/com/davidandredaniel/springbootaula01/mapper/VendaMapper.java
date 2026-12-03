
package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.dto.ItemVendaResponseDTO;
import com.davidandredaniel.springbootaula01.dto.VendaResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Venda;

import java.util.List;

public class VendaMapper {

    private VendaMapper() {
    }

    public static VendaResponseDTO paraResponseDTO(Venda venda) {

        List<ItemVendaResponseDTO> itensDTO = venda.getItens()
                .stream()
                .map(item -> new ItemVendaResponseDTO(
                        item.getProduto().getId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .toList();

        return new VendaResponseDTO(
                venda.getId(),
                venda.getDataVenda(),
                venda.getValorTotal(),
                itensDTO
        );
    }
}
