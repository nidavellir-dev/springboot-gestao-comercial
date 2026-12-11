
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.ProdutoRequestDTO;
import com.davidandredaniel.springbootaula01.dto.ProdutoResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Categoria;
import com.davidandredaniel.springbootaula01.entity.Produto;
import com.davidandredaniel.springbootaula01.exception.CategoriaNaoEncontradaException;
import com.davidandredaniel.springbootaula01.exception.ProdutoNaoEncontradoException;
import com.davidandredaniel.springbootaula01.mapper.ProdutoMapper;
import com.davidandredaniel.springbootaula01.repository.CategoriaRepository;
import com.davidandredaniel.springbootaula01.repository.ProdutoRepository;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProdutoService {

    private final ProdutoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(
            ProdutoRepository repository,
            CategoriaRepository categoriaRepository) {

        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    // 1. Criar um produto
    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(
                        "A categoria com o ID " + dto.getCategoriaId()
                                + " não foi encontrada."
                ));

        Produto produto = new Produto();

        produto.setNome(dto.getNome());
        produto.setPreco(dto.getPreco());
        produto.setCategoria(categoria);

        Produto produtoGuardado = repository.save(produto);

        return ProdutoMapper.paraResponseDTO(produtoGuardado);
    }

    // 2. Listar todos os produtos
    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(ProdutoMapper::paraResponseDTO)
                .toList();
    }

    // Métodos especiais de listagem de produtos usando JPQL
    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarPorPrecoSuperior(BigDecimal preco) {

        return repository.buscarPorPrecoSuperior(preco)
                .stream()
                .map(ProdutoMapper::paraResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarPorCategoriaJPQL(Long categoriaId) {

        return repository.buscarPorCategoria(categoriaId)
                .stream()
                .map(ProdutoMapper::paraResponseDTO)
                .toList();
    }

    // 3. Listar produtos com paginação e ordenação
    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listarPaginado(
            int pagina,
            int tamanho,
            String campoOrdenacao,
            String direcao) {

        if (pagina < 0) {
            throw new IllegalArgumentException(
                    "O número da página não pode ser negativo."
            );
        }

        if (tamanho < 1 || tamanho > 100) {
            throw new IllegalArgumentException(
                    "O tamanho da página deve estar entre 1 e 100."
            );
        }

        if (!campoOrdenacao.equals("id")
                && !campoOrdenacao.equals("nome")
                && !campoOrdenacao.equals("preco")) {

            throw new IllegalArgumentException(
                    "Campo de ordenação inválido. Utilize id, nome ou preco."
            );
        }

        if (!direcao.equalsIgnoreCase("asc")
                && !direcao.equalsIgnoreCase("desc")) {

            throw new IllegalArgumentException(
                    "A direcção deve ser asc ou desc."
            );
        }

        Sort.Direction direcaoOrdenacao =
                Sort.Direction.fromString(direcao);

        Pageable pageable = PageRequest.of(
                pagina,
                tamanho,
                Sort.by(direcaoOrdenacao, campoOrdenacao)
        );

        return repository.findAll(pageable)
                .map(ProdutoMapper::paraResponseDTO);
    }

    // 4. Buscar um produto pelo ID
    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscaPorId(Long id) {

        Produto produto = repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "O produto com o ID " + id + " não foi encontrado."
                ));

        return ProdutoMapper.paraResponseDTO(produto);
    }

    // 5. Actualizar um produto
    @Transactional
    public ProdutoResponseDTO actualizarProduto(
            Long id,
            ProdutoRequestDTO dto) {

        Produto produto = repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "O produto com o ID " + id + " não foi encontrado."
                ));

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(
                        "A categoria com o ID " + dto.getCategoriaId()
                                + " não foi encontrada."
                ));

        produto.setNome(dto.getNome());
        produto.setPreco(dto.getPreco());
        produto.setCategoria(categoria);

        Produto produtoActualizado = repository.save(produto);

        return ProdutoMapper.paraResponseDTO(produtoActualizado);
    }

    // 6. Eliminar um produto
    public void eleminar(Long id) {

        if (!repository.existsById(id)) {
            throw new ProdutoNaoEncontradoException(
                    "O produto com o ID " + id + " não foi encontrado."
            );
        }

        repository.deleteById(id);
    }

    // 7. Listar produtos por categoria
    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarCategorias(Long categoriaId) {

        return repository.findByCategoria_Id(categoriaId)
                .stream()
                .map(ProdutoMapper::paraResponseDTO)
                .toList();
    }

    // 8. Pesquisar produtos por preço superior
    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> ListarPorPrecoSuperior(BigDecimal preco) {

        return repository.findByPrecoGreaterThan(preco)
                .stream()
                .map(ProdutoMapper::paraResponseDTO)
                .toList();
    }

    // 9. Pesquisar produtos por nome
    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> ListarPorNome(String nome) {

        return repository.findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(ProdutoMapper::paraResponseDTO)
                .toList();
    }
}
