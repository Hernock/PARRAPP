<div align="center">

# ⚖️ Peso Líquido

**Calculadora de peso líquido em tempo real para balança de recebimento de mercadorias.**

Desconta automaticamente a tara de caixas e embalagens, organiza as pesagens por fornecedor e gera relatórios prontos para compartilhar.

[![Baixar APK](https://img.shields.io/badge/⬇_Baixar_APK-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Hernock/PARRAPP/releases/download/apk-latest/PesoLiquido.apk)

[Site do app](https://hernock.github.io/PARRAPP/) · [Página de downloads](https://github.com/Hernock/PARRAPP/releases/tag/apk-latest) · Android 7.0 ou superior

</div>

---

## Como instalar

1. No celular Android, toque no botão **Baixar APK** acima.
2. Abra o arquivo `PesoLiquido.apk` baixado.
3. Se o Android pedir, permita **instalar apps de fontes desconhecidas** para o navegador ou gerenciador de arquivos usado.
4. Toque em **Instalar** e abra o app **Peso Líquido**.

> O app não pede nenhuma permissão especial e funciona 100% offline. Os dados ficam salvos apenas no seu aparelho.

## O que o app faz

### Aba Balança
- Digite o **peso bruto** lido na balança de recebimento.
- Informe a **tara por caixa** e a **quantidade de caixas**.
- Informe a **tara por embalagem** e a **quantidade de embalagens**.
- O **peso líquido final** é calculado em tempo real, com o detalhamento completo: peso bruto, tara das caixas, tara das embalagens, total descontado e líquido.
- Aviso automático quando a soma das taras ultrapassa o peso bruto.
- Associe a pesagem a um **fornecedor** e a uma **mercadoria/lote** (opcional).
- **Copie o resumo** ou **salve a pesagem** com um toque.

### Aba Histórico
- Todas as pesagens salvas em um **banco de dados local**, dentro do próprio aparelho. Funciona offline e os registros continuam ali depois de fechar o app.
- **Busca** por fornecedor, mercadoria ou data (dd/mm).
- Filtro por **data** (hoje, ontem e outros períodos) e por **fornecedor**.
- Total das pesagens encontradas, com bruto e líquido somados.
- Cada pesagem pode ser copiada, virar relatório ou ser excluída.

### Aba Fornecedores
- Cadastro de fornecedores com as pesagens agrupadas por cada um.
- **Relatórios** em dois estilos, **detalhado** ou **resumido**, em texto formatado.
- **Copiar** o relatório ou **compartilhar**, inclusive **direto no WhatsApp**.

## Exemplo de cálculo

| Item | Valor |
|---|---|
| Peso bruto | 150,500 kg |
| Tara das caixas (10 × 1,500 kg) | 15,000 kg |
| Tara das embalagens (4 × 0,025 kg) | 0,100 kg |
| **Peso líquido** | **135,400 kg** |

## Tecnologias

- Kotlin e Jetpack Compose (Material 3)
- Room (banco de dados local)
- Arquitetura MVVM com ViewModel e Coroutines
- Build automático com GitHub Actions

## Compilar o projeto

O APK é gerado automaticamente pelo GitHub Actions a cada envio na branch `main` (workflow em `.github/workflows/build-apk.yml`) e publicado na página de [Releases](https://github.com/Hernock/PARRAPP/releases/tag/apk-latest).

Para compilar localmente, é preciso o Android Studio (ou JDK 21 e Android SDK) e um arquivo `debug.keystore` na raiz:

```bash
keytool -genkey -v -keystore debug.keystore -storepass android -alias androiddebugkey \
  -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"
./gradlew assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/`.

## Aviso

Este APK é uma versão de teste (debug), assinada com uma chave de depuração. É adequado para uso pessoal e distribuição direta, mas não para publicação na Play Store.

---

Desenvolvido por **PARRAPP**
