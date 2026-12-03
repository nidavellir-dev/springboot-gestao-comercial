
package com.davidandredaniel.springbootaula01.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.validation.BindException;

import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Erros de validação dos DTOs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarErrosValidacao(
            MethodArgumentNotValidException exception) {

        Map<String, String> erros = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors()
                .forEach(erro -> erros.put(
                        erro.getField(),
                        erro.getDefaultMessage()
                ));

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("status", HttpStatus.BAD_REQUEST.value());
        resposta.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        resposta.put("mensagem", "Existem erros de validação.");
        resposta.put("erros", erros);

        return ResponseEntity.badRequest().body(resposta);
    }

    // 2. Erros de validação de outros objectos
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Map<String, Object>> tratarErroDeBinding(
            BindException exception) {

        Map<String, String> erros = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors()
                .forEach(erro -> erros.put(
                        erro.getField(),
                        erro.getDefaultMessage()
                ));

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("status", HttpStatus.BAD_REQUEST.value());
        resposta.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        resposta.put("mensagem", "Os dados enviados são inválidos.");
        resposta.put("erros", erros);

        return ResponseEntity.badRequest().body(resposta);
    }

    // 3. Produto não encontrado
    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarProdutoNaoEncontrado(
            ProdutoNaoEncontradoException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    // 3.1. Produto Com preco não definido
    @ExceptionHandler(ProdutoComPrecoNaoDefinidoException.class)
    public ResponseEntity<Map<String, Object>> tratarProdutoComPrecoNaoDefinido(
            ProdutoComPrecoNaoDefinidoException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_IMPLEMENTED,
                exception.getMessage()
        );
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> tratarStockInsuficiente(
            StockInsuficienteException exception) {

        return construirRespostaErro(
                HttpStatus.INSUFFICIENT_STORAGE,
                exception.getMessage()
        );
    }

    // 4. Categoria não encontrada
    @ExceptionHandler(CategoriaNaoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> tratarCategoriaNaoEncontrada(
            CategoriaNaoEncontradaException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    // 5. Venda não encontrada
    @ExceptionHandler(VendaNaoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> tratarVendaNaoEncontrada(
            VendaNaoEncontradaException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    // 6. Entidade JPA não encontrada
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> tratarEntidadeNaoEncontrada(
            EntityNotFoundException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_FOUND,
                "O registo solicitado não foi encontrado."
        );
    }

    // 7. Recurso ou endpoint inexistente
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> tratarRecursoNaoEncontrado(
            NoResourceFoundException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_FOUND,
                "O recurso solicitado não foi encontrado."
        );
    }

    // 8. Argumentos inválidos
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> tratarArgumentoInvalido(
            IllegalArgumentException exception) {

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    // 9. Parâmetro com tipo incorrecto
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tratarTipoInvalido(
            MethodArgumentTypeMismatchException exception) {

        String mensagem = "O parâmetro '" + exception.getName()
                + "' recebeu um valor incompatível com o tipo esperado.";

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                mensagem
        );
    }

    // 10. Parâmetro obrigatório em falta
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> tratarParametroEmFalta(
            MissingServletRequestParameterException exception) {

        String mensagem = "O parâmetro obrigatório '"
                + exception.getParameterName()
                + "' não foi informado.";

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                mensagem
        );
    }

    // 11. Cabeçalho obrigatório em falta
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, Object>> tratarCabecalhoEmFalta(
            MissingRequestHeaderException exception) {

        String mensagem = "O cabeçalho obrigatório '"
                + exception.getHeaderName()
                + "' não foi informado.";

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                mensagem
        );
    }

    // 12. JSON inválido ou malformado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarJsonInvalido(
            HttpMessageNotReadableException exception) {

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                "O corpo da requisição contém um JSON inválido ou malformado."
        );
    }

    // 13. Violações de validação
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarViolacaoDeValidacao(
            ConstraintViolationException exception) {

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    // 14. Validação dos parâmetros dos métodos
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacaoDeMetodo(
            HandlerMethodValidationException exception) {

        String mensagem = exception.getAllErrors()
                .stream()
                .map(erro -> erro.getDefaultMessage())
                .filter(texto -> texto != null && !texto.isBlank())
                .distinct()
                .collect(java.util.stream.Collectors.joining("; "));

        if (mensagem.isBlank()) {
            mensagem = "Um ou mais parâmetros da requisição são inválidos.";
        }

        return construirRespostaErro(
                HttpStatus.BAD_REQUEST,
                mensagem
        );
    }

    // 15. Método HTTP não permitido
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> tratarMetodoNaoPermitido(
            HttpRequestMethodNotSupportedException exception) {

        return construirRespostaErro(
                HttpStatus.METHOD_NOT_ALLOWED,
                "O método HTTP utilizado não é permitido neste endpoint."
        );
    }

    // 16. Tipo de conteúdo não suportado
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> tratarTipoConteudoNaoSuportado(
            HttpMediaTypeNotSupportedException exception) {

        return construirRespostaErro(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "O formato de conteúdo enviado não é suportado."
        );
    }

    // 17. Formato de resposta não aceite
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Map<String, Object>> tratarFormatoNaoAceite(
            HttpMediaTypeNotAcceptableException exception) {

        return construirRespostaErro(
                HttpStatus.NOT_ACCEPTABLE,
                "A API não consegue produzir uma resposta no formato solicitado."
        );
    }

    // 18. Conflitos de integridade na base de dados
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarConflitoDeIntegridade(
            DataIntegrityViolationException exception) {

        logger.warn(
                "Conflito de integridade na base de dados.",
                exception
        );

        return construirRespostaErro(
                HttpStatus.CONFLICT,
                "Não foi possível concluir a operação devido a um conflito com os dados existentes."
        );
    }

    // 19. Conflitos de actualização concorrente
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> tratarConflitoDeActualizacao(
            OptimisticLockingFailureException exception) {

        logger.warn(
                "Conflito de actualização concorrente.",
                exception
        );

        return construirRespostaErro(
                HttpStatus.CONFLICT,
                "O registo foi alterado por outra operação. Actualize os dados e tente novamente."
        );
    }

    // 20. Acesso negado
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> tratarAcessoNegado(
            AccessDeniedException exception) {

        return construirRespostaErro(
                HttpStatus.FORBIDDEN,
                "Não tem permissões para executar esta operação."
        );
    }

    // 21. Preservar o estado HTTP das ResponseStatusException
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> tratarResponseStatus(
            ResponseStatusException exception) {

        HttpStatusCode status = exception.getStatusCode();

        HttpStatus statusConhecido = HttpStatus.resolve(status.value());

        String mensagem = exception.getReason();

        if (mensagem == null || mensagem.isBlank()) {
            mensagem = statusConhecido != null
                    ? statusConhecido.getReasonPhrase()
                    : "Ocorreu um erro na requisição.";
        }

        return construirRespostaErro(status, mensagem);
    }

    // 22. Erros inesperados
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarErroInterno(
            Exception exception) {

        logger.error(
                "Ocorreu um erro inesperado na aplicação.",
                exception
        );

        return construirRespostaErro(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno. Tente novamente mais tarde."
        );
    }

    // 23. Construção padronizada das respostas
    private ResponseEntity<Map<String, Object>> construirRespostaErro(
            HttpStatusCode status,
            String mensagem) {

        HttpStatus statusConhecido = HttpStatus.resolve(status.value());

        String descricao = statusConhecido != null
                ? statusConhecido.getReasonPhrase()
                : "HTTP Error";

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("status", status.value());
        resposta.put("error", descricao);
        resposta.put("mensagem", mensagem);

        return ResponseEntity.status(status).body(resposta);
    }
}
