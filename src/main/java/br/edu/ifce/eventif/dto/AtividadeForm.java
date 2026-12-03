package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class AtividadeForm {

    @NotBlank(message = "Informe o título")
    @Size(max = 150, message = "Máximo de 150 caracteres")
    private String titulo;

    @NotNull(message = "Escolha o tipo")
    private TipoAtividade tipo;

    @NotBlank(message = "Informe o ministrante")
    @Size(max = 100, message = "Máximo de 100 caracteres")
    private String ministrante;

    @NotNull(message = "Informe o início")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "Informe o fim")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fim;

    @NotNull(message = "Informe a carga horária")
    @Positive(message = "Deve ser maior que zero")
    private Integer cargaHoraria;

    @NotNull(message = "Informe as vagas")
    @Positive(message = "Deve ser maior que zero")
    private Integer vagas;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public TipoAtividade getTipo() {
        return tipo;
    }

    public void setTipo(TipoAtividade tipo) {
        this.tipo = tipo;
    }

    public String getMinistrante() {
        return ministrante;
    }

    public void setMinistrante(String ministrante) {
        this.ministrante = ministrante;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Integer getVagas() {
        return vagas;
    }

    public void setVagas(Integer vagas) {
        this.vagas = vagas;
    }
}
