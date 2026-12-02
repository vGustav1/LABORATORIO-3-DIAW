package br.pucminas.matriculas.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.NovaOfertaRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;
import br.pucminas.matriculas.service.CurriculoService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.UsuarioService;

@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);
    private static final String SENHA = "senha123";

    private final boolean habilitado;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioService usuarioService;
    private final CurriculoService curriculoService;
    private final MatriculaService matriculaService;

    public DadosIniciais(@Value("${app.seed.enabled}") boolean habilitado, UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
            PasswordEncoder passwordEncoder, UsuarioService usuarioService, CurriculoService curriculoService,
            MatriculaService matriculaService) {
        this.habilitado = habilitado;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioService = usuarioService;
        this.curriculoService = curriculoService;
        this.matriculaService = matriculaService;
    }

    @Override
    public void run(String... args) {
        if (!habilitado || usuarioRepository.count() > 0) {
            return;
        }

        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria Acadêmica");
        secretaria.setLogin("secretaria");
        secretaria.setSenha(passwordEncoder.encode(SENHA));
        usuarioRepository.save(secretaria);

        Curso engenharia = curso("Engenharia de Software", 240);
        Curso computacao = curso("Ciência da Computação", 240);

        Professor ana = professor("Ana Paula Souza", "professor");
        Professor carlos = professor("Carlos Eduardo Lima", "carlos.lima");
        Professor marina = professor("Marina Costa", "marina.costa");

        List<Disciplina> disciplinas = List.of(
                disciplina("ES101", "Algoritmos e Estruturas de Dados", 4, "520.00", engenharia),
                disciplina("ES102", "Programação Modular", 4, "520.00", engenharia),
                disciplina("ES103", "Banco de Dados", 4, "520.00", engenharia),
                disciplina("ES104", "Engenharia de Requisitos", 2, "260.00", engenharia),
                disciplina("ES105", "Desenvolvimento e Integração de Aplicações Web", 4, "520.00", engenharia),
                disciplina("ES106", "Arquitetura de Software", 4, "520.00", engenharia),
                disciplina("ES107", "Teste de Software", 2, "260.00", engenharia),
                disciplina("CC201", "Cálculo I", 4, "480.00", computacao),
                disciplina("CC202", "Sistemas Operacionais", 4, "480.00", computacao));

        Aluno beatriz = aluno("Beatriz Rocha", "aluno", engenharia);
        Aluno bruno = aluno("Bruno Alves", "bruno.alves", engenharia);
        Aluno camila = aluno("Camila Ferreira", "camila.ferreira", engenharia);
        Aluno diego = aluno("Diego Martins", "diego.martins", engenharia);
        Aluno eduarda = aluno("Eduarda Ribeiro", "eduarda.ribeiro", engenharia);
        Aluno felipe = aluno("Felipe Gomes", "felipe.gomes", computacao);
        aluno("Gabriela Nunes", "gabriela.nunes", computacao);

        LocalDate hoje = LocalDate.now();
        Curriculo dados = new Curriculo();
        dados.setSemestre(proximoSemestre(hoje));
        dados.setInicioMatriculas(hoje.minusDays(2));
        dados.setFimMatriculas(hoje.plusDays(30));
        Curriculo curriculo = curriculoService.criar(dados);

        List<Professor> professores = List.of(ana, carlos, marina);
        OfertaDisciplina[] ofertas = new OfertaDisciplina[disciplinas.size()];
        for (int i = 0; i < disciplinas.size(); i++) {
            Professor professor = professores.get(i % professores.size());
            ofertas[i] = curriculoService.adicionarOferta(curriculo.getId(),
                    new NovaOfertaRequest(disciplinas.get(i).getId(), professor.getId()));
        }

        matricular(beatriz, ofertas[0], TipoMatricula.OBRIGATORIA);
        matricular(beatriz, ofertas[4], TipoMatricula.OBRIGATORIA);
        matricular(bruno, ofertas[4], TipoMatricula.OBRIGATORIA);
        matricular(camila, ofertas[4], TipoMatricula.OBRIGATORIA);
        matricular(diego, ofertas[4], TipoMatricula.OPTATIVA);
        matricular(bruno, ofertas[5], TipoMatricula.OBRIGATORIA);
        matricular(eduarda, ofertas[5], TipoMatricula.OPTATIVA);
        matricular(felipe, ofertas[7], TipoMatricula.OBRIGATORIA);

        log.info("Dados de exemplo criados (semestre {}). Usuários: secretaria, professor e aluno, senha {}.",
                curriculo.getSemestre(), SENHA);
    }

    private Curso curso(String nome, int creditos) {
        Curso curso = new Curso();
        curso.setNome(nome);
        curso.setCreditos(creditos);
        return cursoRepository.save(curso);
    }

    private Professor professor(String nome, String login) {
        Professor professor = new Professor();
        professor.setNome(nome);
        professor.setLogin(login);
        professor.setSenha(SENHA);
        return usuarioService.salvarProfessor(null, professor);
    }

    private Aluno aluno(String nome, String login, Curso curso) {
        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setLogin(login);
        aluno.setSenha(SENHA);
        aluno.setCursoId(curso.getId());
        return usuarioService.salvarAluno(null, aluno);
    }

    private Disciplina disciplina(String codigo, String nome, int creditos, String valor, Curso curso) {
        Disciplina disciplina = new Disciplina();
        disciplina.setCodigo(codigo);
        disciplina.setNome(nome);
        disciplina.setCreditos(creditos);
        disciplina.setValor(new BigDecimal(valor));
        disciplina.setCursoId(curso.getId());
        return disciplinaRepository.save(disciplina);
    }

    private void matricular(Aluno aluno, OfertaDisciplina oferta, TipoMatricula tipo) {
        matriculaService.matricular(aluno.getId(), new MatriculaRequest(oferta.getId(), tipo));
    }

    private static String proximoSemestre(LocalDate data) {
        return data.getMonthValue() <= 6 ? data.getYear() + "/2" : (data.getYear() + 1) + "/1";
    }
}
