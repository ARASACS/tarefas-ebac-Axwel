package br.com.axwel.vendaservice.domain;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cópia dos dados do produto no momento em que ele entrou na venda
 * (vem do produto-service).
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Produto {

	public static final String STATUS_ATIVO = "ATIVO";

	private String id;

	private String codigo;

	private String nome;

	private String descricao;

	private BigDecimal valor;

	private String status;

	public boolean isAtivo() {
		return STATUS_ATIVO.equals(status);
	}
}
