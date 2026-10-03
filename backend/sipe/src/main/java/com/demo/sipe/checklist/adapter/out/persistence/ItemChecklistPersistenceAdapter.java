package com.demo.sipe.checklist.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.model.ItemChecklist;

@Component
class ItemChecklistPersistenceAdapter implements ItemChecklistRepositoryPort {

    private final ItemChecklistJpaRepository jpaRepository;

    ItemChecklistPersistenceAdapter(ItemChecklistJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<ItemChecklist> listar(boolean somenteAtivos) {
        var entidades = somenteAtivos ? jpaRepository.findByAtivoTrueOrderByOrdemAsc()
                : jpaRepository.findAllByOrderByOrdemAsc();
        return entidades.stream().map(ItemChecklistJpaEntity::paraDominio).toList();
    }

    @Override
    public Optional<ItemChecklist> buscarPorId(UUID idItem) {
        return jpaRepository.findById(idItem).map(ItemChecklistJpaEntity::paraDominio);
    }

    @Override
    public int maiorOrdem() {
        return jpaRepository.maiorOrdem();
    }

    @Override
    public ItemChecklist salvar(ItemChecklist item) {
        return jpaRepository.save(ItemChecklistJpaEntity.de(item)).paraDominio();
    }

    @Override
    public void salvarTodos(List<ItemChecklist> itens) {
        jpaRepository.saveAll(itens.stream().map(ItemChecklistJpaEntity::de).toList());
    }
}
