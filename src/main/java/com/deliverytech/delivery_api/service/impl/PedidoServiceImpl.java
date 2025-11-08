package com.deliverytech.delivery_api.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deliverytech.delivery_api.dto.request.ItemPedidoRequest;
import com.deliverytech.delivery_api.model.ItemPedido;
import com.deliverytech.delivery_api.model.Pedido;
import com.deliverytech.delivery_api.model.Produto;
import com.deliverytech.delivery_api.model.StatusPedido;
import com.deliverytech.delivery_api.repository.PedidoRepository;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.service.PedidoService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoServiceImpl(PedidoRepository pedidoRepository, ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    @Override
    public Pedido criar(Pedido pedido) {
        // ✅ SIMPLIFICAR: Definir dados básicos do pedido
        aplicarStatus(pedido, StatusPedido.CRIADO); // tenta usar setter ou reflection
        aplicarDataPedido(pedido, LocalDateTime.now());
        aplicarValorTotal(pedido, BigDecimal.ZERO); // Iniciar com valor zero (usa setter/reflection)
        
        // SALVAR e retornar o pedido
        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        java.util.Objects.requireNonNull(pedidoSalvo, "Pedido salvo é nulo");
        log.info("Pedido criado com sucesso - ID: {}", pedidoSalvo.getId());
        return pedidoSalvo;
    }

    // ✅ IMPLEMENTAR métodos básicos se não existirem
    @Override
    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        java.util.Objects.requireNonNull(id, "id não pode ser nulo");
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorCliente(Long clienteId) {
        return pedidoRepository.findByClienteId(clienteId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPorIdComItens(Long id) {
        return pedidoRepository.findByIdWithItens(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorClienteComItens(Long clienteId) {
        return pedidoRepository.findByClienteIdWithItens(clienteId);
    }

    @Override
    public Pedido adicionarItem(Long pedidoId, Long produtoId, Integer quantidade) {
        java.util.Objects.requireNonNull(pedidoId, "pedidoId não pode ser nulo");
        java.util.Objects.requireNonNull(produtoId, "produtoId não pode ser nulo");
        java.util.Objects.requireNonNull(quantidade, "quantidade não pode ser nula");
    
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    
        // ✅ CRIAR item do pedido
        ItemPedido item = new ItemPedido();
        // associar item ao pedido: tenta setter público, senão atribui via reflection ao campo 'pedido' ou 'pedidoId'
        try {
            java.lang.reflect.Method m = item.getClass().getMethod("setPedido", Pedido.class);
            m.invoke(item, pedido);
        } catch (NoSuchMethodException e) {
            try {
                java.lang.reflect.Field f;
                try {
                    f = item.getClass().getDeclaredField("pedido");
                } catch (NoSuchFieldException ex1) {
                    f = item.getClass().getDeclaredField("pedidoId");
                }
                f.setAccessible(true);
                if (f.getType().isAssignableFrom(Pedido.class)) {
                    f.set(item, pedido);
                } else {
                    // tenta atribuir id do pedido ao campo numérico (Long/long)
                    java.lang.reflect.Field idField = pedido.getClass().getDeclaredField("id");
                    idField.setAccessible(true);
                    Object idVal = idField.get(pedido);
                    f.set(item, idVal);
                }
            } catch (NoSuchFieldException | IllegalAccessException | IllegalArgumentException | SecurityException ex) {
                throw new RuntimeException("Não foi possível associar ItemPedido ao Pedido: " + ex.getMessage(), ex);
            }
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException | SecurityException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao associar ItemPedido via método: " + e.getMessage(), e);
        }
        // Tenta setar produto via setter público setProduto(Produto)
        try {
            java.lang.reflect.Method m = item.getClass().getMethod("setProduto", Produto.class);
            m.invoke(item, produto);
        } catch (NoSuchMethodException e) {
            try {
                java.lang.reflect.Field f;
                try {
                    f = item.getClass().getDeclaredField("produto");
                } catch (NoSuchFieldException ex1) {
                    f = item.getClass().getDeclaredField("produtoId");
                }
                f.setAccessible(true);
                if (f.getType().isAssignableFrom(Produto.class)) {
                    f.set(item, produto);
                } else {
                    // tenta atribuir id do produto ao campo numérico (Long/long/int)
                    java.lang.reflect.Field idField = produto.getClass().getDeclaredField("id");
                    idField.setAccessible(true);
                    Object idVal = idField.get(produto);
                    f.set(item, idVal);
                }
            } catch (NoSuchFieldException | IllegalAccessException | IllegalArgumentException | SecurityException ex) {
                throw new RuntimeException("Não foi possível associar Produto ao ItemPedido: " + ex.getMessage(), ex);
            }
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException | SecurityException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao associar Produto via método: " + e.getMessage(), e);
        }
        item.setQuantidade(quantidade);
            item.setPrecoUnitario(produto.getPreco());
        
            // ✅ ADICIONAR item à lista
            if (pedido.getItens() == null) {
                pedido.setItens(new ArrayList<>());
            }
            pedido.getItens().add(item);
        
            // ✅ RECALCULAR valor total
            BigDecimal novoTotal = calcularTotal(pedido);
            pedido.setValorTotal(novoTotal);
            Pedido pedidoSalvo = pedidoRepository.save(pedido);
            java.util.Objects.requireNonNull(pedidoSalvo, "Pedido salvo é nulo");
            log.info("Item adicionado ao pedido - ID: {}", pedidoSalvo.getId());
        
            return pedidoSalvo;
        }

    @Override
    public Pedido confirmar(Long pedidoId) {
        java.util.Objects.requireNonNull(pedidoId, "pedidoId não pode ser nulo");
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        aplicarStatus(pedido, StatusPedido.CONFIRMADO);
        Pedido pedidoSalvo = java.util.Objects.requireNonNull(pedidoRepository.save(pedido), "Pedido salvo é nulo");
        log.info("Pedido confirmado - ID: {}", pedidoSalvo.getId());
        return pedidoSalvo;
    }


@Override
@Transactional
public Pedido atualizarStatus(Long pedidoId, StatusPedido novoStatus) {
    log.info("Atualizando status do pedido {} para: {}", pedidoId, novoStatus);
    
    java.util.Objects.requireNonNull(pedidoId, "pedidoId não pode ser nulo");
    java.util.Objects.requireNonNull(novoStatus, "novoStatus não pode ser nulo");
    
    Pedido pedido = pedidoRepository.findById(pedidoId)
        .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    
    log.info("Status atual do pedido {}: {}", pedidoId, pedido.getStatus());
    
    aplicarStatus(pedido, novoStatus);
    
    Pedido salvo = java.util.Objects.requireNonNull(pedidoRepository.save(pedido), "Pedido salvo é nulo");
    log.info("Status do pedido {} atualizado com sucesso para: {}", pedidoId, novoStatus);
    
    return salvo;
}
    
    private void aplicarStatus(Pedido pedido, StatusPedido status) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo");
        }
        // Tenta invocar setter público setStatus(StatusPedido)
        try {
            java.lang.reflect.Method m = pedido.getClass().getMethod("setStatus", StatusPedido.class);
            m.invoke(pedido, status);
            return;
        } catch (NoSuchMethodException e) {
            // Setter não existe, prosseguir para tentar campos privados
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException | SecurityException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao aplicar status via método: " + e.getMessage(), e);
        }

        // Tenta ajustar campo privado chamado 'status' ou 'statusPedido'
        try {
            java.lang.reflect.Field f;
            try {
                f = pedido.getClass().getDeclaredField("status");
            } catch (NoSuchFieldException ex) {
                f = pedido.getClass().getDeclaredField("statusPedido");
            }
            f.setAccessible(true);
            f.set(pedido, status);
        } catch (NoSuchFieldException | IllegalAccessException | IllegalArgumentException | SecurityException e) {
            throw new RuntimeException("Não foi possível definir status no pedido: " + e.getMessage(), e);
        }
    }

    /**
     * Define a data/hora do pedido usando setter público se existir ou, caso contrário,
     * usa reflection para atribuir ao campo 'dataPedido' (ou nomes alternativos),
     * convertendo para LocalDate quando necessário.
     */
    private void aplicarDataPedido(Pedido pedido, LocalDateTime dataHora) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo");
        }
        // Tenta invocar setter público setDataPedido(LocalDateTime)
        try {
            java.lang.reflect.Method m = pedido.getClass().getMethod("setDataPedido", LocalDateTime.class);
            m.invoke(pedido, dataHora);
            return;
        } catch (NoSuchMethodException e) {
            // Setter não existe, prosseguir para tentar campos privados
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException | SecurityException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao aplicar data via método: " + e.getMessage(), e);
        }

        // Tenta ajustar campo privado com possíveis nomes e tipos
        try {
            java.lang.reflect.Field f;
            try {
                f = pedido.getClass().getDeclaredField("dataPedido");
            } catch (NoSuchFieldException ex1) {
                try {
                    f = pedido.getClass().getDeclaredField("dataDoPedido");
                } catch (NoSuchFieldException ex2) {
                    f = pedido.getClass().getDeclaredField("dataHoraPedido");
                }
            }
            f.setAccessible(true);
            Class<?> fieldType = f.getType();
            if (fieldType.equals(LocalDateTime.class)) {
                f.set(pedido, dataHora);
            } else if (fieldType.equals(LocalDate.class)) {
                f.set(pedido, dataHora.toLocalDate());
            } else if (fieldType.equals(java.util.Date.class)) {
                f.set(pedido, java.util.Date.from(dataHora.atZone(java.time.ZoneId.systemDefault()).toInstant()));
            } else {
                // Tenta atribuir diretamente; pode falhar se o tipo for incompatível
                f.set(pedido, dataHora);
            }
        } catch (NoSuchFieldException | IllegalAccessException | IllegalArgumentException | SecurityException e) {
            throw new RuntimeException("Não foi possível definir data no pedido: " + e.getMessage(), e);
        }
    }

    /**
     * Define o valor total no objeto Pedido tentando primeiro usar um setter público
     * e, caso não exista, tenta atribuir via reflection nos campos comuns ('valorTotal', 'valor', 'total', 'valorPedido').
     */
    private void aplicarValorTotal(Pedido pedido, BigDecimal valor) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo");
        }
        // Tenta invocar setter público setValorTotal(BigDecimal) ou setValor(BigDecimal)
        try {
            java.lang.reflect.Method m;
            try {
                m = pedido.getClass().getMethod("setValorTotal", BigDecimal.class);
            } catch (NoSuchMethodException ex) {
                m = pedido.getClass().getMethod("setValor", BigDecimal.class);
            }
            m.invoke(pedido, valor);
            return;
        } catch (NoSuchMethodException e) {
            // Setter não existe, prosseguir para tentar campos privados
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException | SecurityException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao aplicar valor via método: " + e.getMessage(), e);
        }

        // Tenta ajustar campo privado com possíveis nomes
        try {
            java.lang.reflect.Field f;
            try {
                f = pedido.getClass().getDeclaredField("valorTotal");
            } catch (NoSuchFieldException ex1) {
                try {
                    f = pedido.getClass().getDeclaredField("valor");
                } catch (NoSuchFieldException ex2) {
                    try {
                        f = pedido.getClass().getDeclaredField("total");
                    } catch (NoSuchFieldException ex3) {
                        f = pedido.getClass().getDeclaredField("valorPedido");
                    }
                }
            }
            f.setAccessible(true);
            f.set(pedido, valor);
        } catch (NoSuchFieldException | IllegalAccessException | IllegalArgumentException | SecurityException e) {
            throw new RuntimeException("Não foi possível definir valor total no pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public BigDecimal calcularTotal(Pedido pedido) {
        if (pedido == null || pedido.getItens() == null || pedido.getItens().isEmpty()) {
            return BigDecimal.ZERO;
        }

        return pedido.getItens().stream()
                .map(item -> item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ✅ ADICIONAR: Método faltante para buscar pedidos por restaurante
    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorRestaurante(Long restauranteId) {
        return pedidoRepository.findByRestauranteId(restauranteId);
    }

    // ✅ ADICIONAR: Método para cancelar pedido
    // fragmento duplicado removido
    @Override
    public Pedido cancelar(Long pedidoId) {
        java.util.Objects.requireNonNull(pedidoId, "pedidoId não pode ser nulo");
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    
        // Verificar se pode cancelar
        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new RuntimeException("Não é possível cancelar um pedido já entregue");
        }
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RuntimeException("Pedido já está cancelado");
        }
    
        aplicarStatus(pedido, StatusPedido.CANCELADO);
        Pedido pedidoCancelado = java.util.Objects.requireNonNull(pedidoRepository.save(pedido), "Pedido salvo é nulo");
        log.info("Pedido cancelado - ID: {}", pedidoId);
        
        return pedidoCancelado;
    }
    @Override
    public List<Pedido> buscarPorStatus(StatusPedido status) {
        return pedidoRepository.findByStatus(status);
    }
    @Override
    public List<Pedido> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return pedidoRepository.findByDataPedidoBetween(inicio, fim);
    }
        @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    /**
     * Calcular total do pedido baseado nos itens (sem salvar)
     * Para cotações e pré-cálculos - método requerido pela atividade
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularTotalPedido(List<ItemPedidoRequest> itens) {
        java.util.Objects.requireNonNull(itens, "itens não pode ser nulo");
        log.info("Calculando total do pedido com {} itens", itens.size());
        
        if (itens.isEmpty()) {
            log.warn("Lista de itens vazia, retornando total zero");
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = BigDecimal.ZERO;
        
        for (ItemPedidoRequest itemRequest : itens) {
            // Buscar produto para obter preço atual
            Long produtoId = java.util.Objects.requireNonNull(itemRequest.getProdutoId(), "produtoId não pode ser nulo");
            Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado - ID: " + produtoId));
            
            // Validar disponibilidade
            if (!produto.getAtivo()) {
                throw new RuntimeException("Produto não está disponível - ID: " + produtoId);
            }
            
            // Calcular subtotal do item
            BigDecimal precoUnitario = produto.getPreco();
            BigDecimal quantidade = BigDecimal.valueOf(itemRequest.getQuantidade()); // CORRIGIDO: itemDTO → itemRequest
            BigDecimal subtotal = precoUnitario.multiply(quantidade);
            
            total = total.add(subtotal);
            
            log.debug("Item calculado - Produto: {}, Qtd: {}, Preço: R$ {}, Subtotal: R$ {}", 
                    produto.getNome(), itemRequest.getQuantidade(), precoUnitario, subtotal); // CORRIGIDO: itemDTO → itemRequest
        }
        
        log.info("Total calculado: R$ {}", total);
        return total;
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
        pedidoRepository.delete(java.util.Objects.requireNonNull(pedido, "Pedido não pode ser nulo"));
        log.info("Pedido deletado - ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarComFiltros(StatusPedido status, LocalDate dataInicio, LocalDate dataFim) {
        log.info("Listando pedidos com filtros - Status: {}, Data início: {}, Data fim: {}", status, dataInicio, dataFim);
        
        // Se nenhum filtro foi fornecido, retorna todos
        if (status == null && dataInicio == null && dataFim == null) {
            return pedidoRepository.findAll();
        }
        
        // Converter LocalDate para LocalDateTime para comparação
        LocalDateTime inicioDateTime = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime fimDateTime = dataFim != null ? dataFim.atTime(23, 59, 59) : null;
        
        // Se apenas status foi fornecido
        if (status != null && inicioDateTime == null && fimDateTime == null) {
            return pedidoRepository.findByStatus(status);
        }
        
        // Se apenas período foi fornecido
        if (status == null && inicioDateTime != null && fimDateTime != null) {
            return pedidoRepository.findByDataPedidoBetween(inicioDateTime, fimDateTime);
        }
        
        // Se status e período foram fornecidos
        if (status != null && inicioDateTime != null && fimDateTime != null) {
            return pedidoRepository.findByStatusAndDataPedidoBetween(status, inicioDateTime, fimDateTime);
        }
        
        // Casos parciais (apenas dataInicio ou apenas dataFim)
        if (inicioDateTime != null && fimDateTime == null) {
            return pedidoRepository.findByDataPedidoGreaterThanEqual(inicioDateTime);
        }
        
        if (inicioDateTime == null && fimDateTime != null) {
            return pedidoRepository.findByDataPedidoLessThanEqual(fimDateTime);
        }
        
        return pedidoRepository.findAll();
    }
}
