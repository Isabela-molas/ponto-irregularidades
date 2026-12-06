package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.ColaboradorRequest;
import br.com.equipe10.ponto.dto.ColaboradorResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.repository.JornadaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * MODELO DE REFERÊNCIA: as outras entidades devem seguir este mesmo padrão
 * (Request DTO -> Service com regras -> Entity -> Repository -> Response DTO).
 */
@Service
public class ColaboradorService {

    private final ColaboradorRepository colaboradorRepository;
    private final JornadaRepository jornadaRepository;

    public ColaboradorService(ColaboradorRepository colaboradorRepository, JornadaRepository jornadaRepository) {
        this.colaboradorRepository = colaboradorRepository;
        this.jornadaRepository = jornadaRepository;
    }

    @Transactional
    public ColaboradorResponse criar(ColaboradorRequest req) {
        // RN01: matrícula e CPF são únicos
        if (colaboradorRepository.existsByMatricula(req.matricula())) {
            throw new RegraNegocioException("Já existe um colaborador com a matrícula " + req.matricula() + ".");
        }
        if (colaboradorRepository.existsByCpf(req.cpf())) {
            throw new RegraNegocioException("Já existe um colaborador cadastrado com este CPF.");
        }
        Colaborador c = new Colaborador();
        preencher(c, req);
        c.setCpf(req.cpf());
        c.setMatricula(req.matricula());
        return ColaboradorResponse.from(colaboradorRepository.save(c));
    }

    @Transactional(readOnly = true)
    public List<ColaboradorResponse> listar() {
        return colaboradorRepository.findAll().stream().map(ColaboradorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ColaboradorResponse buscarPorId(Long id) {
        return ColaboradorResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ColaboradorResponse atualizar(Long id, ColaboradorRequest req) {
        Colaborador c = buscarEntidade(id);
        if (!c.getMatricula().equals(req.matricula())) {
            throw new RegraNegocioException("A matrícula não pode ser alterada.");
        }
        preencher(c, req);
        return ColaboradorResponse.from(c);
    }

    /** Não apagamos colaborador (o histórico de ponto precisa ser mantido): apenas desativamos. */
    @Transactional
    public void desativar(Long id) {
        buscarEntidade(id).setAtivo(false);
    }

    /** Usado por outros services (ex.: RegistroPontoService). */
    public Colaborador buscarEntidade(Long id) {
        return colaboradorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador " + id + " não encontrado."));
    }

    private void preencher(Colaborador c, ColaboradorRequest req) {
        c.setNome(req.nome());
        c.setEmail(req.email());
        c.setCargo(req.cargo());
        c.setDepartamento(req.departamento());
        if (req.jornadaId() != null) {
            Jornada j = jornadaRepository.findById(req.jornadaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Jornada " + req.jornadaId() + " não encontrada."));
            c.setJornada(j);
        }
    }
}
