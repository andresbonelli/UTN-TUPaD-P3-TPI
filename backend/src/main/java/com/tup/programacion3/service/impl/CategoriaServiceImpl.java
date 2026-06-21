package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.categoria.CategoriaRequestDTO;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.repository.CategoriaRepository;
import com.tup.programacion3.repository.ProductoRepository;
import com.tup.programacion3.service.CategoriaService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CategoriaServiceImpl extends AbstractService<Categoria> implements CategoriaService {

    private final CategoriaRepository repository;
    private final ProductoRepository productoRepository;

    public CategoriaServiceImpl(CategoriaRepository repository, ProductoRepository productoRepository) {
        super(repository, Categoria.class);
        this.repository = repository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public CategoriaResponseDTO save(CategoriaRequestDTO request) throws EntidadExistenteException {
        verificarExistente(request, null);
        Categoria categoria = repository.save(request.toEntity());
        log.info("Categoria creada: {}", categoria);
        return CategoriaResponseDTO.toDto(categoria);
    }

    @Override
    public CategoriaResponseDTO findById(Long id) {
        Categoria categoria = obtener(id);
        return CategoriaResponseDTO.toDto(categoria);
    }

    @Override
    public List<CategoriaResponseDTO> findAll() {
        return repository.findAll().stream().filter(c -> !c.isEliminado()).map(CategoriaResponseDTO::toDto).toList();
    }

    @Override
    @Transactional
    public CategoriaResponseDTO update(CategoriaRequestDTO request, Long id) throws EntidadExistenteException {
        verificarExistente(request, id);
        Categoria categoria = obtener(id);
        request.applyTo(categoria);
        repository.save(categoria);
        log.info("Categoria actualizada: {}", categoria);
        return CategoriaResponseDTO.toDto(categoria);
    }

    private void verificarExistente(CategoriaRequestDTO request, Long id) throws EntidadExistenteException {
        Optional<Categoria> existente = repository.findByNombreIgnoreCase(request.nombre()).filter(c -> !c.isEliminado());
        if (existente.isPresent() && !existente.get().getId().equals(id)) {
            throw new EntidadExistenteException("Ya existe una categoría con ese nombre");
        }
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (productoRepository.existsByCategoriaIdAndEliminadoIsFalse(id)) {
            throw new IllegalStateException("No se puede eliminar una categoría con productos asociados.");
        }
        Categoria categoria = obtener(id);
        categoria.borradoLogico();
        repository.save(categoria);
    }

}
