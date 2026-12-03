
package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.dto.CategoriaResponseDTO;
import com.davidandredaniel.springbootaula01.dto.ProdutoResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Produto;

public class ProdutoMapper {

    private ProdutoMapper() {
    }

    public static ProdutoResponseDTO paraResponseDTO(Produto produto) {

        CategoriaResponseDTO categoriaDTO = null;

        if (produto.getCategoria() != null) {
            categoriaDTO = new CategoriaResponseDTO(
                    produto.getCategoria().getId(),
                    produto.getCategoria().getNome()
            );
        }

        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                categoriaDTO
        );
    }
}

