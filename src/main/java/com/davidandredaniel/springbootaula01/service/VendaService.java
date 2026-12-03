
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.ItemVendaRequestDTO;
import com.davidandredaniel.springbootaula01.dto.VendaRequestDTO;
import com.davidandredaniel.springbootaula01.dto.VendaResponseDTO;
import com.davidandredaniel.springbootaula01.entity.ItemVenda;
import com.davidandredaniel.springbootaula01.entity.Produto;
import com.davidandredaniel.springbootaula01.entity.Venda;
import com.davidandredaniel.springbootaula01.exception.ProdutoComPrecoNaoDefinidoException;
import com.davidandredaniel.springbootaula01.exception.ProdutoNaoEncontradoException;
import com.davidandredaniel.springbootaula01.exception.VendaNaoEncontradaException;
import com.davidandredaniel.springbootaula01.mapper.VendaMapper;
import com.davidandredaniel.springbootaula01.repository.ProdutoRepository;
import com.davidandredaniel.springbootaula01.repository.VendaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final StockService stockService;

    public VendaService(
            VendaRepository vendaRepository,
            ProdutoRepository produtoRepository,
            StockService stockService
    ) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.stockService = stockService;
    }

    // REGISTAR VENDA
    @Transactional
    public VendaResponseDTO criarVenda(VendaRequestDTO dto) {

        Venda venda = new Venda();

        venda.setDataVenda(LocalDateTime.now());

        BigDecimal valorTotal = BigDecimal.ZERO;

        // CONSTRUIR OS ITENS DA VENDA
        for (ItemVendaRequestDTO itemDTO : dto.getItens()) {

            Produto produto = produtoRepository.findById(itemDTO.getProdutoId())
                    .orElseThrow(() ->
                            new ProdutoNaoEncontradoException(
                                    "Produto não encontrado: " + itemDTO.getProdutoId()
                            )
                    );

            if (produto.getPreco() == null) {
                throw new ProdutoComPrecoNaoDefinidoException(
                        "O produto não possui preço definido: " + produto.getId()
                );
            }

            BigDecimal precoUnitario = produto.getPreco();

            BigDecimal subtotal = precoUnitario.multiply(
                    BigDecimal.valueOf(itemDTO.getQuantidade())
            );

            ItemVenda item = new ItemVenda();

            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(precoUnitario);
            item.setSubtotal(subtotal);

            venda.adicionarItem(item);

            valorTotal = valorTotal.add(subtotal);
        }

        // CALCULAR O VALOR TOTAL
        venda.setValorTotal(valorTotal);

        // GUARDAR A VENDA
        Venda vendaSalva = vendaRepository.save(venda);

        // REGISTAR AS SAÍDAS NO STOCK
        for (ItemVenda item : vendaSalva.getItens()) {

            stockService.registrarSaida(
                    item.getProduto().getId(),
                    item.getQuantidade(),
                    "Venda #" + vendaSalva.getId()
            );
        }

        // DEVOLVER A VENDA EM DTO
        return VendaMapper.paraResponseDTO(vendaSalva);
    }

    // LISTAR TODAS AS VENDAS
    @Transactional(readOnly = true)
    public List<VendaResponseDTO> listarVendas() {

        return vendaRepository
                .findAllByOrderByDataVendaDesc()
                .stream()
                .map(VendaMapper::paraResponseDTO)
                .toList();
    }

    // BUSCAR VENDA POR ID
    @Transactional(readOnly = true)
    public VendaResponseDTO buscarVendaPorId(Long id) {

        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() ->
                        new VendaNaoEncontradaException(
                                "Venda não encontrada: " + id
                        )
                );

        return VendaMapper.paraResponseDTO(venda);
    }
}
