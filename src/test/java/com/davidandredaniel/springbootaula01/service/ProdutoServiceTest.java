
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.ProdutoRequestDTO;
import com.davidandredaniel.springbootaula01.dto.ProdutoResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Categoria;
import com.davidandredaniel.springbootaula01.entity.Produto;
import com.davidandredaniel.springbootaula01.exception.CategoriaNaoEncontradaException;
import com.davidandredaniel.springbootaula01.exception.ProdutoNaoEncontradoException;
import com.davidandredaniel.springbootaula01.repository.CategoriaRepository;
import com.davidandredaniel.springbootaula01.repository.ProdutoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    // Simula o repositório de produtos.
    @Mock
    private ProdutoRepository repository;

    // Simula o repositório de categorias.
    @Mock
    private CategoriaRepository categoriaRepository;

    // Recebe automaticamente os mocks através do construtor.
    @InjectMocks
    private ProdutoService produtoService;

    private Categoria categoria;
    private Produto produto;

    // Prepara os dados utilizados nos testes.
    @BeforeEach
    void configurarDados() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Informática");

        produto = new Produto();
        produto.setId(1L);
        produto.setNome("SSD Kingston 1TB");
        produto.setPreco(BigDecimal.valueOf(75432));
        produto.setCategoria(categoria);
    }

    // Testa a criação de um produto.
    @Test
    void deveCriarProdutoComSucesso() {
        ProdutoRequestDTO dto = criarRequestDTO();

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(repository.save(any(Produto.class)))
                .thenAnswer(invocation -> {
                    Produto guardado = invocation.getArgument(0);
                    guardado.setId(1L);
                    return guardado;
                });

        ProdutoResponseDTO resultado = produtoService.criar(dto);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("SSD Kingston 1TB", resultado.getNome());
        assertEquals(0, resultado.getPreco().compareTo(new BigDecimal("75000.0")));

        verify(repository).save(any(Produto.class));
    }

    // Testa a criação com uma categoria inexistente.
    @Test
    void naoDeveCriarProdutoComCategoriaInexistente() {
        ProdutoRequestDTO dto = criarRequestDTO();

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CategoriaNaoEncontradaException.class,
                () -> produtoService.criar(dto)
        );

        verify(repository, never()).save(any(Produto.class));
    }

    // Testa a listagem de todos os produtos.
    @Test
    void deveListarTodosOsProdutos() {
        when(repository.findAll())
                .thenReturn(List.of(produto));

        List<ProdutoResponseDTO> resultado =
                produtoService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("SSD Kingston 1TB", resultado.get(0).getNome());
        assertNotNull(resultado.get(0).getCategoria());

        verify(repository).findAll();
    }

    // Testa a pesquisa de um produto pelo ID.
    @Test
    void deveBuscarProdutoPorId() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(produto));

        ProdutoResponseDTO resultado =
                produtoService.buscaPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("SSD Kingston 1TB", resultado.getNome());
    }

    // Testa a pesquisa de um produto inexistente.
    @Test
    void deveLancarExcepcaoQuandoProdutoNaoExiste() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.buscaPorId(99L)
        );
    }

    // Testa a actualização de um produto.
    @Test
    void deveActualizarProdutoComSucesso() {
        ProdutoRequestDTO dto = criarRequestDTO();
        dto.setNome("SSD Kingston 2TB");
        dto.setPreco(new BigDecimal("95000.0"));

        when(repository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(repository.save(any(Produto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProdutoResponseDTO resultado =
                produtoService.actualizarProduto(1L, dto);

        assertEquals("SSD Kingston 2TB", resultado.getNome());
        assertEquals(0, resultado.getPreco().compareTo(new BigDecimal("95000.0")));

        verify(repository).save(produto);
    }

    // Testa a actualização de um produto inexistente.
    @Test
    void naoDeveActualizarProdutoInexistente() {
        ProdutoRequestDTO dto = criarRequestDTO();

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.actualizarProduto(99L, dto)
        );

        verify(repository, never()).save(any(Produto.class));
    }

    // Testa a actualização com uma categoria inexistente.
    @Test
    void naoDeveActualizarComCategoriaInexistente() {
        ProdutoRequestDTO dto = criarRequestDTO();

        when(repository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CategoriaNaoEncontradaException.class,
                () -> produtoService.actualizarProduto(1L, dto)
        );

        verify(repository, never()).save(any(Produto.class));
    }

    // Testa a eliminação de um produto existente.
    @Test
    void deveEliminarProdutoComSucesso() {
        when(repository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> produtoService.eleminar(1L));

        verify(repository).deleteById(1L);
    }

    // Testa a eliminação de um produto inexistente.
    @Test
    void naoDeveEliminarProdutoInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.eleminar(99L)
        );

        verify(repository, never()).deleteById(anyLong());
    }

    // Testa a listagem paginada.
    @Test
    void deveListarProdutosPaginados() {
        Page<Produto> paginaProdutos = new PageImpl<>(
                List.of(produto),
                PageRequest.of(0, 10),
                1
        );

        when(repository.findAll(any(PageRequest.class)))
                .thenReturn(paginaProdutos);

        Page<ProdutoResponseDTO> resultado =
                produtoService.listarPaginado(0, 10, "nome", "asc");

        assertEquals(1, resultado.getTotalElements());
        assertEquals(
                "SSD Kingston 1TB",
                resultado.getContent().get(0).getNome()
        );
    }

    // Testa a rejeição de uma página negativa.
    @Test
    void naoDeveAceitarPaginaNegativa() {
        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.listarPaginado(-1, 10, "id", "asc")
        );

        verify(repository, never()).findAll(any(PageRequest.class));
    }

    // Testa a rejeição de um tamanho de página inválido.
    @Test
    void naoDeveAceitarTamanhoDePaginaInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.listarPaginado(0, 0, "id", "asc")
        );

        verify(repository, never()).findAll(any(PageRequest.class));
    }

    // Testa a rejeição de um campo de ordenação inválido.
    @Test
    void naoDeveAceitarCampoDeOrdenacaoInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.listarPaginado(0, 10, "categoria", "asc")
        );
    }

    // Testa a rejeição de uma direção de ordenação inválida.
    @Test
    void naoDeveAceitarDireccaoDeOrdenacaoInvalida() {
        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.listarPaginado(0, 10, "id", "aleatoria")
        );
    }

    // Testa a pesquisa de produtos por nome.
    @Test
    void deveListarProdutosPorNome() {
        when(repository.findByNomeContainingIgnoreCase("SSD"))
                .thenReturn(List.of(produto));

        List<ProdutoResponseDTO> resultado =
                produtoService.ListarPorNome("SSD");

        assertEquals(1, resultado.size());
        assertEquals("SSD Kingston 1TB", resultado.get(0).getNome());
    }

    // Testa a pesquisa de produtos por categoria.
    @Test
    void deveListarProdutosPorCategoria() {
        when(repository.findByCategoria_Id(1L))
                .thenReturn(List.of(produto));

        List<ProdutoResponseDTO> resultado =
                produtoService.listarCategorias(1L);

        assertEquals(1, resultado.size());
        assertEquals("SSD Kingston 1TB", resultado.get(0).getNome());
    }

    // Cria um DTO de pedido para reutilização nos testes.
    private ProdutoRequestDTO criarRequestDTO() {
        ProdutoRequestDTO dto = new ProdutoRequestDTO();
        dto.setNome("SSD Kingston 1TB");
        dto.setPreco(new BigDecimal("75000.0"));
        dto.setCategoriaId(1L);
        return dto;
    }
}
