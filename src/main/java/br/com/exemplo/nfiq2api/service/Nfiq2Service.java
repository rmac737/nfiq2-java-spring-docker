package br.com.exemplo.nfiq2api.service;

import br.com.exemplo.nfiq2api.dto.GetNfiq2Response;
import br.com.exemplo.nfiq2api.dto.GetListNfiq2RequestItem;
import br.com.exemplo.nfiq2api.jna.Nfiq2Api;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import jakarta.annotation.PostConstruct;
import org.jnbis.api.Jnbis;
import org.jnbis.api.handler.BitmapHandler;
import org.jnbis.api.model.Bitmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

@Service
public class Nfiq2Service {

    private static final Logger LOGGER = LoggerFactory.getLogger(Nfiq2Service.class);

    private final String libraryPath;
    private final Semaphore requestSemaphore;
    private final Semaphore nativeCallSemaphore;
    private final ExecutorService listExecutor;

    private Nfiq2Api nfiq2Api;
    private String version;
    private String openCvVersion;

    public Nfiq2Service(
            @Value("${nfiq2.library.path}") String libraryPath,
            @Value("${nfiq2.max-concurrent-requests:20}") int maxConcurrentRequests,
            @Value("${nfiq2.max-concurrent-calls:20}") int maxConcurrentCalls,
            @Value("${nfiq2.list.parallelism:10}") int listParallelism
    ) {
        this.libraryPath = libraryPath;

        if (maxConcurrentRequests <= 0) {
            throw new IllegalArgumentException("nfiq2.max-concurrent-requests deve ser maior que zero.");
        }
        if (maxConcurrentCalls <= 0) {
            throw new IllegalArgumentException("nfiq2.max-concurrent-calls deve ser maior que zero.");
        }
        if (listParallelism <= 0) {
            throw new IllegalArgumentException("nfiq2.list.parallelism deve ser maior que zero.");
        }

        this.requestSemaphore = new Semaphore(maxConcurrentRequests, true);
        this.nativeCallSemaphore = new Semaphore(maxConcurrentCalls, true);
        this.listExecutor = Executors.newFixedThreadPool(listParallelism);
    }

    @PostConstruct
    public void init() {
        this.nfiq2Api = Native.load(libraryPath, Nfiq2Api.class);

        IntByReference major = new IntByReference();
        IntByReference minor = new IntByReference();
        IntByReference patch = new IntByReference();
        PointerByReference ocvRef = new PointerByReference();

        nfiq2Api.GetNfiq2Version(major, minor, patch, ocvRef);

        this.openCvVersion = ocvRef.getValue() != null ? ocvRef.getValue().getString(0) : "unknown";
        this.version = major.getValue() + "." + minor.getValue() + "." + patch.getValue();

        PointerByReference hashRef = new PointerByReference();
        Pointer errorPtr = nfiq2Api.InitNfiq2(hashRef);

        if (errorPtr != null) {
            String initMessage = errorPtr.getString(0);
            if (initMessage != null && !initMessage.isBlank()) {
                LOGGER.warn("InitNfiq2 retornou mensagem: {}", initMessage);
            }
        }

        String initHash = hashRef.getValue() != null ? hashRef.getValue().getString(0) : null;
        LOGGER.info("InitNfiq2 hash/contexto recebido: {}", initHash);
        LOGGER.info("Concorrencia maxima de requisicoes HTTP NFIQ2: {}", requestSemaphore.availablePermits());
        LOGGER.info("Concorrencia maxima de chamadas NFIQ2: {}", nativeCallSemaphore.availablePermits());
    }

    public <T> T executeWithRequestLimit(Supplier<T> action) {
        if (!requestSemaphore.tryAcquire()) {
            throw new TooManyRequestsException("Limite de requisicoes simultaneas atingido. Tente novamente em instantes.");
        }

        try {
            return action.get();
        } finally {
            requestSemaphore.release();
        }
    }

    public GetNfiq2Response compute(String wsqBase64, int fingerPosition, int ppi) {
        byte[] wsqBytes;
        try {
            wsqBytes = Base64.getDecoder().decode(wsqBase64);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("wsqBase64 invalido.", ex);
        }

        if (wsqBytes.length == 0) {
            throw new IllegalArgumentException("Imagem WSQ vazia nao e permitida.");
        }

        BitmapHandler handler = Jnbis.wsq().decode(wsqBytes);
        Bitmap bitmap = handler.asBitmap();

        if (bitmap == null) {
            throw new IllegalArgumentException("Nao foi possivel decodificar a imagem WSQ.");
        }

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        byte[] pixels = bitmap.getPixels();

        if (pixels == null || pixels.length == 0 || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Imagem WSQ vazia nao e permitida.");
        }

        if (!nativeCallSemaphore.tryAcquire()) {
            throw new TooManyRequestsException("Limite de requisicoes simultaneas atingido. Tente novamente em instantes.");
        }

        int score;
        try {
            score = nfiq2Api.ComputeNfiq2Score(
                    fingerPosition,
                    pixels,
                    pixels.length,
                    width,
                    height,
                    ppi
            );
        } finally {
            nativeCallSemaphore.release();
        }

        String guid = UUID.randomUUID().toString();

        return new GetNfiq2Response(score, width, height, fingerPosition, guid, version, openCvVersion);
    }

    public List<GetNfiq2Response> computeList(List<GetListNfiq2RequestItem> items) {
        List<Future<GetNfiq2Response>> futures = items.stream()
                .map(item -> listExecutor.submit(() -> compute(item.getWsqBase64(), item.getFingerPosition(), item.getPpi())))
                .toList();

        return futures.stream().map(future -> {
            try {
                return future.get();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Thread interrompida durante processamento paralelo da lista.", ex);
            } catch (ExecutionException ex) {
                Throwable cause = ex.getCause();
                if (cause instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new IllegalStateException("Falha ao processar item da lista.", cause);
            }
        }).toList();
    }
}
