# Pesquisa inicial de mercado

Levantamento exploratório de fontes oficiais em **26/11/2026**. Não representa validação de demanda, análise jurídica ou comparação exaustiva. Não foram definidos preços a partir deste levantamento.

| Referência | Evidência observada | Implicação para investigar |
| --- | --- | --- |
| [ZapSign — modelos](https://clients.zapsign.com.br/help/modelos-o-que-s%C3%A3o-e-como-usar) | Modelos reutilizáveis com campos preenchíveis são parte do fluxo de geração de documentos. | Facilidade de preenchimento e reutilização são expectativas relevantes; validar quais modelos o público realmente repete. |
| [Contraktor — API](https://developers.contraktor.com.br/) | Modelos DOCX servem de base para gerar contratos com formulários; a gestão de modelos integra um produto mais amplo. | Investigar necessidade de DOCX e integrações; não assumir que apenas HTML/PDF atende o público. |
| [Contraktor — materiais](https://www.contraktor.com.br/materiais-gratuitos) | Há materiais e modelos gratuitos associados ao produto. | Disponibilizar modelos, isoladamente, provavelmente não basta para diferenciar a solução. |

## Hipótese inicial do produto

Um fluxo simples para preparar minutas, mantendo seu preenchimento no navegador, pode ser útil para pessoas e pequenos negócios que repetem acordos semelhantes. **É uma hipótese**, ainda não validada. Não há evidência suficiente para afirmar que os concorrentes não oferecem controles equivalentes de privacidade.

O diferencial a testar é a combinação de simplicidade, modelos adequados ao público e processamento local. A escolha dos três exemplos implementados serve para exercitar a arquitetura; não é uma conclusão de mercado.

## Perguntas para as próximas iterações

1. Quem cria o contrato: profissional autônomo, escritório, pequeno negócio ou consumidor?
2. Quais documentos aparecem com maior frequência e quanto tempo gastam na preparação?
3. Precisam de edição no Word, PDF final, assinatura eletrônica ou somente uma minuta?
4. Como entendem a perda do preenchimento ao fechar a página? Preferem download manual ou recuperação local opcional?
5. Pagariam por modelos revisados, personalização, marca própria, produtividade ou integrações?
6. Qual limite gratuito permite experimentar o produto sem impedir seu valor principal?

Antes de definir planos, entrevistar usuários do segmento escolhido e observar o preparo de um documento real usando dados fictícios. Não introduzir valores de assinatura ou limites arbitrários na implementação inicial.
