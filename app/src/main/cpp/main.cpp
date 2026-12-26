#include <jni.h>
#include <string>
#include <vector>
#include <fstream>
#include <thread>
#include <atomic>
#include <cstdint>
#include <cstring>
#include <android/log.h>
#include <android/native_window.h>
#include <android/native_window_jni.h>

#define LOG_TAG "PS4EmuCore"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Cabeçalho básico ELF64 (usado nos executáveis do PS4)
struct Elf64Header {
    uint8_t e_ident[16];     // Número mágico e arquitetura
    uint16_t e_type;         // Tipo do arquivo (executável, lib, etc.)
    uint16_t e_machine;      // Arquitetura (x86-64 = 0x3E)
    uint32_t e_version;
    uint64_t e_entry;        // Endereço inicial de execução (Entry Point)
    uint64_t e_phoff;        // Offset dos Program Headers
    uint64_t e_shoff;        // Offset dos Section Headers
    uint32_t e_flags;
    uint16_t e_ehsize;
    uint16_t e_phentsize;
    uint16_t e_phnum;        // Quantidade de segmentos
    uint16_t e_shentsize;
    uint16_t e_shnum;
    uint16_t e_shstrndx;
};

// Estado global do controle (atualizado pelo Kotlin)
struct PadState {
    std::atomic<uint32_t> buttons{0};
};

// Subsistema de Áudio básico (buffer PCM 48kHz stereo, padrão do PS4)
struct AudioSubsystem {
    std::atomic<bool> enabled{true};
    std::atomic<float> volume{1.0f};
    std::vector<int16_t> pcmBuffer;

    void init(int bufferSize = 4096) {
        pcmBuffer.resize(bufferSize, 0);
        LOGI("Subsistema de audio inicializado (48kHz Stereo, buffer=%d).", bufferSize);
    }
};

// Subsistema Gráfico básico (controle de resolução interna e fps)
struct GraphicsSubsystem {
    std::atomic<int> renderWidth{1280};
    std::atomic<int> renderHeight{720};
    std::atomic<bool> showDebugOverlay{true};
};

// Estado básico dos registradores de CPU x86-64 (PS4)
struct CpuState {
    uint64_t rax = 0, rbx = 0, rcx = 0, rdx = 0;
    uint64_t rsi = 0, rdi = 0, rbp = 0, rsp = 0;
    uint64_t rip = 0; // Ponteiro de instrução (Instruction Pointer)
};

// Gerenciador de Syscalls do PS4 (FreeBSD / Orbis OS)
class SyscallHandler {
public:
    static void handle(int syscallNumber, PadState& pad) {
        switch (syscallNumber) {
            case 1: // sys_write
                LOGI("Syscall: sys_write chamada");
                break;
            case 54: // sys_ioctl (ex: leitura do DualShock 4)
                LOGI("Syscall: sys_ioctl | Estado dos botoes: %u", pad.buttons.load());
                break;
            case 11: // sys_munmap
            case 12: // sys_mprotect
                break;
            default:
                LOGI("Syscall nao implementada: %d", syscallNumber);
                break;
        }
    }
};

// Contexto do jogo com leitor ELF e thread de execução
class GameContext {
public:
    std::string filePath;
    std::atomic<bool> isRunning{false};
    std::thread emuThread;
    std::vector<uint8_t> memoryBuffer;
    uint64_t entryPoint = 0;
    PadState padState;
    CpuState cpu;
    AudioSubsystem audio;
    GraphicsSubsystem graphics;
    ANativeWindow* window = nullptr;
    std::string gameDir;

    GameContext(const std::string& path) : filePath(path) {
        // Extrai a pasta raiz do jogo para montar o sistema de arquivos virtual (/app0)
        size_t lastSlash = path.find_last_of("/\\");
        if (lastSlash != std::string::npos) {
            gameDir = path.substr(0, lastSlash);
        } else {
            gameDir = ".";
        }
        audio.init();
    }

    ~GameContext() {
        stop();
        if (window != nullptr) {
            ANativeWindow_release(window);
            window = nullptr;
        }
    }

    // Conecta a Surface do Android para renderização direta (framebuffer)
    void setSurface(ANativeWindow* newWindow) {
        if (window != nullptr) {
            ANativeWindow_release(window);
        }
        window = newWindow;
        if (window != nullptr) {
            ANativeWindow_setBuffersGeometry(window, 0, 0, WINDOW_FORMAT_RGBA_8888);
            LOGI("Surface de video conectada ao nucleo nativo.");
        }
    }

    // Executa uma instrução x86-64 simulada/interpretada básica
    void stepInstruction() {
        if (cpu.rip >= memoryBuffer.size()) {
            cpu.rip = 0; // Reinicia para evitar crash no esqueleto
            return;
        }

        uint8_t opcode = memoryBuffer[cpu.rip];
        switch (opcode) {
            case 0x90: // NOP (No Operation)
                cpu.rip += 1;
                break;
            case 0x0F: // Possível instrução de 2 bytes (ex: 0F 05 = SYSCALL)
                if (cpu.rip + 1 < memoryBuffer.size() && memoryBuffer[cpu.rip + 1] == 0x05) {
                    SyscallHandler::handle(static_cast<int>(cpu.rax), padState);
                    cpu.rip += 2;
                } else {
                    cpu.rip += 1;
                }
                break;
            case 0xC3: // RET
                cpu.rip += 1;
                break;
            default:
                // Opcode ainda não implementado no interpretador
                cpu.rip += 1;
                break;
        }
    }

    // Desenha um frame de teste diretamente na SurfaceView
    void renderFrame(uint32_t frameCount) {
        if (window == nullptr) return;

        ANativeWindow_Buffer buffer;
        if (ANativeWindow_lock(window, &buffer, nullptr) == 0) {
            uint32_t* pixels = static_cast<uint32_t*>(buffer.bits);
            uint32_t buttons = padState.buttons.load();

            // Cor de fundo reage ao estado dos botões (feedback visual imediato)
            uint32_t bgColor = (buttons != 0) ? 0xFF3366FF : 0xFF101820;

            for (int y = 0; y < buffer.height; ++y) {
                for (int x = 0; x < buffer.width; ++x) {
                    pixels[y * buffer.stride + x] = bgColor;
                }
            }

            // Desenha um quadrado móvel simples representando o loop de vídeo a 60 FPS
            int boxSize = 80;
            int bx = (frameCount * 6) % (buffer.width - boxSize);
            int by = (buffer.height / 2) - (boxSize / 2);
            for (int y = by; y < by + boxSize; ++y) {
                for (int x = bx; x < bx + boxSize; ++x) {
                    if (y >= 0 && y < buffer.height && x >= 0 && x < buffer.width) {
                        pixels[y * buffer.stride + x] = 0xFF00FFCC;
                    }
                }
            }

            ANativeWindow_unlockAndPost(window);
        }
    }

    // Abre o executável, verifica se é ELF/SELF e carrega na memória
    bool loadExecutable() {
        std::ifstream file(filePath, std::ios::binary | std::ios::ate);
        if (!file.is_open()) {
            LOGE("Erro: Nao foi possivel abrir o arquivo: %s", filePath.c_str());
            return false;
        }

        std::streamsize size = file.tellg();
        file.seekg(0, std::ios::beg);

        if (size < static_cast<std::streamsize>(sizeof(Elf64Header))) {
            LOGE("Erro: Arquivo muito pequeno para ser um executavel valido.");
            return false;
        }

        memoryBuffer.resize(size);
        if (!file.read(reinterpret_cast<char*>(memoryBuffer.data()), size)) {
            LOGE("Erro ao ler os bytes do executavel.");
            return false;
        }

        // Verifica a assinatura ELF (0x7F 'E' 'L' 'F')
        if (memoryBuffer[0] == 0x7F && memoryBuffer[1] == 'E' &&
            memoryBuffer[2] == 'L' && memoryBuffer[3] == 'F') {
            auto* header = reinterpret_cast<Elf64Header*>(memoryBuffer.data());
            entryPoint = header->e_entry;
            cpu.rip = (entryPoint < memoryBuffer.size()) ? entryPoint : 0;
            LOGI("ELF64 valido carregado! Tamanho: %lld bytes | Entry Point: 0x%llx",
                 static_cast<long long>(size),
                 static_cast<unsigned long long>(entryPoint));
            return true;
        }

        // Verifica a assinatura SELF do PS4 (0x4F 0x15 0x3D 0x1D)
        if (memoryBuffer[0] == 0x4F && memoryBuffer[1] == 0x15 &&
            memoryBuffer[2] == 0x3D && memoryBuffer[3] == 0x1D) {
            LOGI("Arquivo SELF (eboot.bin de PS4) detectado! Tamanho: %lld bytes",
                 static_cast<long long>(size));
            // Nota: Jogos comerciais precisam ser descriptografados (dumpados) antes da leitura ELF.
            return true;
        }

        LOGE("Formato desconhecido. Esperado ELF ou SELF.");
        return false;
    }

    // Inicia o loop de emulação em segundo plano
    bool start() {
        LOGI("Montando /app0 em: %s", gameDir.c_str());
        if (!loadExecutable()) {
            return false;
        }

        isRunning = true;
        emuThread = std::thread([this]() {
            LOGI("Thread de emulacao iniciada para: %s", filePath.c_str());
            uint32_t frameCount = 0;

            while (isRunning) {
                // 1. Executa um pequeno lote de instruções no interpretador x86-64
                for (int i = 0; i < 64; ++i) {
                    stepInstruction();
                }

                // 2. Processa leitura de controle
                if (padState.buttons.load() != 0) {
                    SyscallHandler::handle(54, padState);
                }

                // 3. Renderiza o frame na SurfaceView conectada
                renderFrame(frameCount++);

                // ~60 FPS
                std::this_thread::sleep_for(std::chrono::milliseconds(16));
            }

            LOGI("Thread de emulacao encerrada.");
        });

        return true;
    }

    void stop() {
        isRunning = false;
        if (emuThread.joinable()) {
            emuThread.join();
        }
    }
};

static GameContext* currentGame = nullptr;

// Inicializa o núcleo do emulador
extern "C"
JNIEXPORT jboolean JNICALL
Java_com_revolution_ps4_emulator_EmulatorCore_initEmulator(
        JNIEnv *env,
        jobject thiz) {
    LOGI("Nucleo PS4Emu inicializado.");
    return JNI_TRUE;
}

// Recebe a Surface do Android para o C++ poder desenhar na tela
extern "C"
JNIEXPORT void JNICALL
Java_com_revolution_ps4_ui_TouchControlsView_setSurface(
        JNIEnv *env,
        jobject thiz,
        jobject surface) {

    if (currentGame == nullptr) return;

    if (surface != nullptr) {
        ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
        currentGame->setSurface(window);
    } else {
        currentGame->setSurface(nullptr);
    }
}

// Recebe o caminho do eboot.bin / elf importado e inicia o núcleo
extern "C"
JNIEXPORT jboolean JNICALL
Java_com_revolution_ps4_ui_TouchControlsView_launchGame(
        JNIEnv *env,
        jobject thiz,
        jstring gamePath) {

    if (currentGame != nullptr) {
        delete currentGame;
        currentGame = nullptr;
    }

    const char* nativePath = env->GetStringUTFChars(gamePath, nullptr);
    std::string pathStr(nativePath);
    env->ReleaseStringUTFChars(gamePath, nativePath);

    currentGame = new GameContext(pathStr);
    return currentGame->start() ? JNI_TRUE : JNI_FALSE;
}

// Atualiza o estado dos botões enviados pela TouchControlsView
extern "C"
JNIEXPORT void JNICALL
Java_com_revolution_ps4_ui_TouchControlsView_sendButtonInput(
        JNIEnv *env,
        jobject thiz,
        jint buttonCode,
        jboolean isPressed) {

    if (currentGame == nullptr) return;

    uint32_t mask = 1u << (buttonCode - 1);
    if (isPressed == JNI_TRUE) {
        currentGame->padState.buttons |= mask;
    } else {
        currentGame->padState.buttons &= ~mask;
    }
}
