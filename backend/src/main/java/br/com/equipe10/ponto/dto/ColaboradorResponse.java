package br.com.equipe10.ponto.dto;

import br.com.equipe10.ponto.model.Colaborador;

public record ColaboradorResponse(Long id, String nome, String matricula, String email,
                                  String cargo, String departamento, boolean ativo, Long jornadaId) {

    public static ColaboradorResponse from(Colaborador c) {
        return new ColaboradorResponse(c.getId(), c.getNome(), c.getMatricula(), c.getEmail(),
                c.getCargo(), c.getDepartamento(), c.isAtivo(),
                c.getJornada() != null ? c.getJornada().getId() : null);
    }
}
