
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.CategoriaResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Categoria;
import com.davidandredaniel.springbootaula01.exception.CategoriaNaoEncontradaException;
import com.davidandredaniel.springbootaula01.mapper.CategoriaMapper;
import com.davidandredaniel.springbootaula01.repository.CategoriaRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // CRIAR CATEGORIA
    public CategoriaResponseDTO criar(CategoriaResponseDTO dto) {

        Categoria categoria = new Categoria();
        categoria.setNome(dto.getNome());

        Categoria categoriaGuardada = categoriaRepository.save(categoria);

        return CategoriaMapper.paraResponseDTO(categoriaGuardada);
    }

    // LISTAR TODAS AS CATEGORIAS
    public List<CategoriaResponseDTO> listarTodos() {

        return categoriaRepository.findAll()
                .stream()
                .map(CategoriaMapper::paraResponseDTO)
                .toList();
    }

    // BUSCAR CATEGORIA POR ID
    public CategoriaResponseDTO buscaPorId(Long id) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNaoEncontradaException(
                        "A categoria com o ID " + id + " não foi encontrada."
                ));

        return CategoriaMapper.paraResponseDTO(categoria);
    }

    // ACTUALIZAR CATEGORIA
    public CategoriaResponseDTO atualizarCategoria(
            Long id,
            CategoriaResponseDTO dto) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNaoEncontradaException(
                        "A categoria com o ID " + id + " não foi encontrada."
                ));

        categoria.setNome(dto.getNome());

        Categoria categoriaActualizada = categoriaRepository.save(categoria);

        return CategoriaMapper.paraResponseDTO(categoriaActualizada);
    }

    // ELIMINAR CATEGORIA
    public void eliminar(Long id) {

        if (!categoriaRepository.existsById(id)) {
            throw new CategoriaNaoEncontradaException(
                    "A categoria com o ID " + id + " não foi encontrada."
            );
        }

        categoriaRepository.deleteById(id);
    }
}
