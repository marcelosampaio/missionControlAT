
package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    void deveRetornarMissaoProntaParaLancamento() {
        Missao missao = criarMissao(
                StatusMissao.PLANEJADA,
                List.of("Lia", "Mateus"),
                Year.now().getValue()
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        var resposta = avaliacaoMissaoService.avaliar(1L);

        assertEquals(1L, resposta.missaoId());
        assertTrue(resposta.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resposta.mensagem());

        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    void deveReprovarMissaoComStatusDiferenteDePlanejada() {
        Missao missao = criarMissao(
                StatusMissao.EM_ANDAMENTO,
                List.of("Lia", "Mateus"),
                Year.now().getValue()
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        var resposta = avaliacaoMissaoService.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada", resposta.mensagem());

        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    void deveReprovarMissaoSemTripulantes() {
        Missao missao = criarMissao(
                StatusMissao.PLANEJADA,
                List.of(),
                Year.now().getValue()
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        var resposta = avaliacaoMissaoService.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa ter ao menos um tripulante", resposta.mensagem());

        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    void deveReprovarMissaoComAnoDeLancamentoNoPassado() {
        Missao missao = criarMissao(
                StatusMissao.PLANEJADA,
                List.of("Lia", "Mateus"),
                Year.now().getValue() - 1
        );

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        var resposta = avaliacaoMissaoService.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("O ano de lançamento não pode estar no passado", resposta.mensagem());

        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    void deveLancarExcecaoQuandoMissaoNaoExistir() {
        when(missaoService.buscarPeloId(1L)).thenReturn(null);

        assertThrows(
                NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(1L)
        );

        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    void deveLancarExcecaoQuandoIdForNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(null)
        );

        verifyNoInteractions(missaoService);
    }

    @Test
    void deveLancarExcecaoQuandoIdForZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(0L)
        );

        verifyNoInteractions(missaoService);
    }

    @Test
    void deveLancarExcecaoQuandoIdForNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(-1L)
        );

        verifyNoInteractions(missaoService);
    }

    private Missao criarMissao(StatusMissao status, List<String> tripulantes, int anoLancamento) {
        Missao missao = new Missao();
        missao.setId(1L);
        missao.setNome("Missão de teste");
        missao.setDestino("Lua");
        missao.setAnoLancamento(anoLancamento);
        missao.setStatus(status);
        missao.setTripulantes(tripulantes);
        missao.setEmail("teste@missao.com");
        return missao;
    }
}
