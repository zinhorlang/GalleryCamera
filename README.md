# Gallery Camera

Aplicativo Android que se registra como opção para solicitações `ACTION_IMAGE_CAPTURE` e permite escolher uma imagem existente.

## Compatibilidade e limites

- `minSdk 23`, `targetSdk 35` (compatível com versões modernas do Android, incluindo Android 16).
- Quando o app solicitante envia `MediaStore.EXTRA_OUTPUT`, o Gallery Camera copia a imagem escolhida para o URI de destino.
- Sem `EXTRA_OUTPUT`, retorna uma miniatura no extra `data`, conforme o contrato clássico de captura de câmera.
- Não consegue substituir fluxos que abrem a câmera diretamente por CameraX, por SDK próprio, ou que exigem uma câmera física/validação de captura ao vivo. O Android ou o próprio app também pode ignorar handlers externos.

## Gerar o APK pelo GitHub Actions

1. Envie esta pasta para um repositório GitHub.
2. Abra a aba **Actions**.
3. Execute **Build Gallery Camera APK** (ou faça push na branch `main`).
4. Abra a execução concluída e baixe o artefato `GalleryCamera-debug-apk`.
5. Extraia o ZIP do artefato e instale `app-debug.apk` no Android.

## Teste

Depois de instalar, abra um app que ofereça a ação padrão de tirar foto. Se o Android mostrar uma lista de aplicativos, escolha **Gallery Camera**. Se quiser, defina como opção padrão apenas depois de confirmar que funciona no app desejado.
