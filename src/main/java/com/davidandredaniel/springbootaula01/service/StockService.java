
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.StockRequestDTO;
import com.davidandredaniel.springbootaula01.dto.StockResponseDTO;
import com.davidandredaniel.springbootaula01.dto.MovimentoEstoqueResponseDTO;

import com.davidandredaniel.springbootaula01.entity.MovimentoEstoque;
import com.davidandredaniel.springbootaula01.entity.Produto;
import com.davidandredaniel.springbootaula01.entity.Stock;
import com.davidandredaniel.springbootaula01.entity.TipoMovimento;

import com.davidandredaniel.springbootaula01.exception.ProdutoNaoEncontradoException;
import com.davidandredaniel.springbootaula01.mapper.MovimentoEstoqueMapper;
import com.davidandredaniel.springbootaula01.mapper.StockMapper;
import com.davidandredaniel.springbootaula01.repository.MovimentoEstoqueRepository;
import com.davidandredaniel.springbootaula01.repository.ProdutoRepository;
import com.davidandredaniel.springbootaula01.repository.StockRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentoEstoqueRepository movimentoEstoqueRepository;

    public StockService(
            StockRepository stockRepository,
            ProdutoRepository produtoRepository,
            MovimentoEstoqueRepository movimentoEstoqueRepository) {

        this.stockRepository = stockRepository;
        this.produtoRepository = produtoRepository;
        this.movimentoEstoqueRepository = movimentoEstoqueRepository;
    }

    // CRIAR STOCK PARA UM PRODUTO
    @Transactional
    public StockResponseDTO criarStock(StockRequestDTO request) {

        Produto produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() ->
                        new ProdutoNaoEncontradoException("Produto não encontrado"));

        if (stockRepository.existsByProdutoId(request.getProdutoId())) {
            throw new IllegalArgumentException(
                    "Este produto já possui um registo de stock");
        }

        if (request.getQuantidadeMinima() == null
                || request.getQuantidadeMinima() < 0) {

            throw new IllegalArgumentException(
                    "A quantidade mínima não pode ser negativa ou nula");
        }

        Stock stock = new Stock();

        stock.setProduto(produto);
        stock.setQuantidade_actual(0);
        stock.setQuantidade_minima(request.getQuantidadeMinima());

        Stock stockGuardado = stockRepository.save(stock);

        return StockMapper.paraResponseDTO(stockGuardado);
    }

    // CONSULTAR STOCK DE UM PRODUTO
    @Transactional(readOnly = true)
    public StockResponseDTO consultarStock(Long produtoId) {

        Stock stock = buscarStock(produtoId);

        return StockMapper.paraResponseDTO(stock);
    }

    // LISTAR TODOS OS STOCKS
    @Transactional(readOnly = true)
    public List<StockResponseDTO> listarStock() {

        return stockRepository.findAll()
                .stream()
                .map(StockMapper::paraResponseDTO)
                .toList();
    }

    // ACTUALIZAR QUANTIDADE MÍNIMA
    @Transactional
    public StockResponseDTO actualizarQuantidadeMinima(
            Long produtoId,
            Integer quantidadeMinima) {

        if (quantidadeMinima == null || quantidadeMinima < 0) {
            throw new IllegalArgumentException(
                    "A quantidade mínima não pode ser negativa");
        }

        Stock stock = buscarStock(produtoId);

        stock.setQuantidade_minima(quantidadeMinima);

        Stock stockActualizado = stockRepository.save(stock);

        return StockMapper.paraResponseDTO(stockActualizado);
    }

    // REGISTAR ENTRADA DE MERCADORIA
    @Transactional
    public StockResponseDTO registrarEntrada(
            Long produtoId,
            Integer quantidade,
            String motivo) {

        validarMovimento(quantidade, motivo);

        Stock stock = buscarStockComBloqueio(produtoId);

        stock.setQuantidade_actual(
                stock.getQuantidade_actual() + quantidade);

        registrarMovimento(
                stock, TipoMovimento.ENTRADA, quantidade, motivo);

        Stock stockActualizado = stockRepository.save(stock);

        return StockMapper.paraResponseDTO(stockActualizado);
    }

    // REGISTAR SAÍDA DE MERCADORIA
    @Transactional
    public StockResponseDTO registrarSaida(
            Long produtoId,
            Integer quantidade,
            String motivo) {

        validarMovimento(quantidade, motivo);

        Stock stock = buscarStockComBloqueio(produtoId);

        if (stock.getQuantidade_actual() < quantidade) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para realizar esta operação");
        }

        stock.setQuantidade_actual(
                stock.getQuantidade_actual() - quantidade);

        registrarMovimento(
                stock, TipoMovimento.SAIDA, quantidade, motivo);

        Stock stockActualizado = stockRepository.save(stock);

        return StockMapper.paraResponseDTO(stockActualizado);
    }

    // CONSULTAR HISTÓRICO DE MOVIMENTOS DE UM PRODUTO
    @Transactional(readOnly = true)
    public List<MovimentoEstoqueResponseDTO> listarMovimentos(Long produtoId) {

        Stock stock = buscarStock(produtoId);

        return movimentoEstoqueRepository
                .findByStockIdOrderByDataMovimentoDesc(stock.getId())
                .stream()
                .map(MovimentoEstoqueMapper::paraResponseDTO)
                .toList();
    }

    // PROCURAR STOCK PELO ID DO PRODUTO
    private Stock buscarStock(Long produtoId) {

        return stockRepository.findByProdutoId(produtoId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Stock não encontrado para este produto"));
    }

    // PROCURAR STOCK E BLOQUEAR O REGISTO PARA ESCRITA
    private Stock buscarStockComBloqueio(Long produtoId) {

        return stockRepository.findByProdutoIdComBloqueio(produtoId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Stock não encontrado para este produto"));
    }

    // REGISTAR MOVIMENTO NO HISTÓRICO
    private void registrarMovimento(
            Stock stock,
            TipoMovimento tipo,
            Integer quantidade,
            String motivo) {

        MovimentoEstoque movimento = new MovimentoEstoque();

        movimento.setStock(stock);
        movimento.setTipo(tipo);
        movimento.setQuantidade(quantidade);
        movimento.setMotivo(motivo);
        movimento.setDataMovimento(LocalDateTime.now());

        movimentoEstoqueRepository.save(movimento);
    }

    // VALIDAR DADOS DO MOVIMENTO
    private void validarMovimento(Integer quantidade, String motivo) {

        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser superior a zero");
        }

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                    "O motivo do movimento é obrigatório");
        }
    }
}
