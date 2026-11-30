# InfoConsult — Sistema Cliente-Servidor Seguro (Projeto Integrador III-A)

Aplicação Java de linha de comando (CLI) desenvolvida para consulta centralizada de informações institucionais utilizando Sockets TCP/IP multithread, criptografia simétrica **AES-128/CBC com IV aleatório**, persistência em arquivo texto e log de auditoria.

## Arquitetura e Arquivos

* `src/SegurancaUtil.java`: Implementa a cifragem e decifragem `AES/CBC/PKCS5Padding` com geração de Vetor de Inicialização (IV) aleatório de 16 bytes via `SecureRandom` e codificação Base64.
* `src/Servidor.java`: Servidor TCP multithread (porta `5000`) que carrega informações do arquivo `dados.txt`, valida o token de acesso e registra todas as operações em `auditoria.log`.
* `src/Cliente.java`: Terminal interativo para realização de consultas institucionais e simulação de tentativa de acesso não autorizado (Opção 5).
* `dados.txt` *(gerado automaticamente)*: Base de conhecimento editável no formato `chave=valor`.
* `auditoria.log` *(gerado automaticamente)*: Histórico cronológico de acessos autorizados, bloqueados e falhas de integridade.

## Como Compilar e Executar

1. Certifique-se de possuir o **Java JDK 17** ou superior instalado.
2. Acesse a pasta `src` pelo terminal e compile os arquivos com codificação UTF-8:
   ```bash
   javac -encoding UTF-8 SegurancaUtil.java Servidor.java Cliente.java
