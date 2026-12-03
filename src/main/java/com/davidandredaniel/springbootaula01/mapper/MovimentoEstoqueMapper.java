
package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.dto.MovimentoEstoqueResponseDTO;
import com.davidandredaniel.springbootaula01.entity.MovimentoEstoque;

public class MovimentoEstoqueMapper {

    private MovimentoEstoqueMapper() {
    }

    public static MovimentoEstoqueResponseDTO paraResponseDTO(
            MovimentoEstoque movimento) {

        return new MovimentoEstoqueResponseDTO(
                movimento.getId(),
                movimento.getStock().getProduto().getId(),
                movimento.getStock().getProduto().getNome(),
                movimento.getTipo(),
                movimento.getQuantidade(),
                movimento.getMotivo(),
                movimento.getDataMovimento()
        );
    }
}
