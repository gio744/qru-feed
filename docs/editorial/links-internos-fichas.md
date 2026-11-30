# Links internos nas fichas operacionais

Requisito funcional solicitado em 2026-11-30. Implementação pendente.

- Cada hipótese de não autuação deve distinguir ausência de infração, enquadramento alternativo e hipótese ainda não revisada.
- Quando houver enquadramento alternativo confirmado, apresentar código completo e descrição, com ação para abrir a ficha correspondente pelo código, sem nova pesquisa nem conexão externa.
- Oferecer também acesso ao dispositivo correspondente do CTB, quando disponível no catálogo local.
- Preservar a pilha de navegação para retornar à ficha anterior.
- Não criar links para códigos inexistentes, revogados ou não confirmados. Se o destino não estiver disponível, indicar indisponibilidade sem simular conteúdo aprovado.
- As referências alternativas devem ter evidência oficial e revisão editorial; não inferir infrações automaticamente a partir de texto livre.
- Manter validação de integridade e aprovação do pacote. Não ativar minutas.

## Critérios de aceitação

1. Abrir uma ficha alternativa por toque, em modo avião.
2. Retornar à ficha de origem, preservando posição quando possível.
3. Ausência de infração não gera sugestão de autuação.
4. Destino inexistente não provoca falha nem navegação incorreta.
5. Referências múltiplas são exibidas separadamente.
6. Revisar fichas anteriores antes da publicação.

Escopo: branch isolada de homologação. Sem alteração de main, publicação ou substituição de APK.
