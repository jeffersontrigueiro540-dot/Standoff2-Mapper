# Standoff2-Mapper

Aplicativo Android para perfis de sensibilidade e mapeamento de entrada com foco em acessibilidade e personalização do HUD. Entrada prevista: touch, teclado/mouse e controles Bluetooth (o suporte efetivo depende do Android e do jogo).

## Tecla 2 → gesto de arrastar

O serviço de acessibilidade pode converter a tecla física 2 em um gesto de arrastar configurável. Isso ajuda em HUDs nos quais a troca para a pistola exige arrastar.

1. Instale o APK de debug publicado pelo GitHub Actions.
2. Abra Standoff Mapper e ajuste início/fim X/Y em porcentagem da tela, apontando para a região correta do seu HUD.
3. Salve e ative o serviço em Configurações Android → Acessibilidade → Apps instalados/baixados → Standoff Mapper.
4. Teste no modo treino e ajuste as coordenadas.

Os valores iniciais são exemplos, não um layout universal. O serviço captura a tecla 2 enquanto estiver habilitado. Para desativar, desligue o serviço nas configurações de Acessibilidade.

## Sensibilidade

O campo de sensibilidade guarda seu valor de referência. O Android não pode alterar automaticamente a sensibilidade interna do Standoff 2 por este app. Ajuste-a dentro do próprio jogo e refine no treino.

## Build

O workflow Android build compila app-debug.apk em cada push para main e publica o APK como artefato do GitHub Actions.

## Limitações

- A entrega de teclas globais varia entre fabricantes, versões do Android, teclados e jogos. Alguns jogos podem consumir a tecla antes do serviço de acessibilidade.
- O gesto é uma simulação de toque por Acessibilidade Android, não um bypass de anti-cheat. Não há garantia de aceitação pelo jogo nem compatibilidade com todas as versões.
- Não é possível prometer ausência total de bugs sem compilar e testar em dispositivos reais. Faça primeiro o teste no modo treino.
