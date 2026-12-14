# Ajuda

O ShopList mostra uma lista de compras do Home Assistant – ou uma lista offline salva apenas neste dispositivo. As alterações são sincronizadas em tempo real com o Home Assistant e com os outros dispositivos. Sem conexão, o app as guarda e envia depois.

[toc] Índice

## A tela principal

![Tela principal](main.webp)

- Escreve os novos artigos no campo «Novo item». As sugestões vêm do teu histórico de produtos. O símbolo ao lado do campo escolhe a secção da loja (uma etiqueta vazia significa «Sem categoria»), «+» adiciona o artigo. O símbolo do leitor no campo lê um código de barras.
- Toca na caixa para marcar um artigo como feito. Toca no nome ou na imagem do produto para abrir a janela do produto: título, secção e, nos produtos lidos, imagem e alias.
- Mantenha um item pressionado e arraste-o para ordenar a lista. Os itens concluídos ficam embaixo e são removidos com “Limpar concluídos”.
- No separador «Listas» defines se os novos artigos vão para o topo ou para o fundo, se aparecem os ícones de categoria e as imagens dos produtos e se «Limpar concluídos» é mostrado.

### Mudar de lista

![Menu de listas](list_menu.webp)

Toque no nome da lista no canto superior esquerdo. São oferecidas todas as listas de tarefas do Home Assistant; a atual aparece marcada.

## Ler produtos

Também podes adicionar artigos com a câmara. A função está desligada no início; liga-a no separador «Listas», em «Leitura de códigos de barras».

- O símbolo do leitor no campo «Novo item» abre a câmara. Mantém o código de barras dentro da moldura; é reconhecido sozinho.
- A app pergunta ao Open Food Facts, uma base de dados aberta de alimentos, o nome, a imagem e a categoria. Para isso precisa do teu consentimento: dás-lo no primeiro arranque ou no separador «Listas», e podes retirá-lo aí a qualquer momento. Os produtos encontrados ficam no dispositivo e não são consultados de novo.
- Se o produto já estiver por fazer na lista, a app avisa e não adiciona um segundo artigo.
- A app guarda o código de barras no item do Home Assistant. Assim, outros dispositivos com o ShopList também mostram o produto com a imagem.

### A janela do produto

![Janela do produto](product.webp)

- A janela do produto abre-se depois de uma leitura e quando tocas num artigo. Aqui alteras o título e a secção.
- Como sugestões aparecem o nome do Open Food Facts, também com a marca, e os teus alias. Um alias é um título que deste a um produto, por exemplo «12 x Leite». Na leitura seguinte, o último usado fica pré-selecionado; ✕ apaga um alias.
- A app lembra-se da secção escolhida para o produto.
- Toca na imagem para a ver em grande. A seta circular volta a carregar os dados do produto do Open Food Facts e define a secção encontrada lá.
- «Ler o próximo» adiciona o artigo e volta logo a abrir a câmara.
- Em «Mais ações», «Associar código de barras» liga o artigo a um produto com uma leitura, «Pesquisar no Open Food Facts» encontra-o pelo nome. Ambos substituem também um produto já associado.
- A nota em baixo abre a página do produto. Os produtos que não são alimentos vêm das bases de dados irmãs (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Lojas: uma ordem para cada estabelecimento

Cada estabelecimento é organizado de um jeito. Uma loja memoriza em que ordem você percorre as seções e quais seções existem.

- Na loja, a lista segue o seu percurso – sem ir e voltar.
- Seções que um estabelecimento não tem (por ex. frios no atacarejo) podem ser ocultadas. Elas deixam de ser oferecidas para novos itens.
- Exemplo: “Supermercado” com a padaria na entrada, “Atacarejo” com as bebidas primeiro, “Feira” só com produtos frescos.

## Ligar listas e lojas

Cada lista tem a sua loja. A loja de cada lista é definida na guia “Listas”; listas sem loja usam a primeira. Ao mudar de lista – no app ou no relógio –, os itens são ordenados na hora conforme a loja dela.

- Exemplo: lista “Farmácia” com a loja “Atacarejo”, lista “Feira” com a loja “Feira”. Basta tocar na lista e a ordem está certa.

## As configurações

As configurações têm cinco guias. Mude tocando em um ícone ou deslizando para o lado. Alterações na conexão, na exibição da lista e nas lojas são aplicadas com “Salvar”; os interruptores agem na hora. O (i) ao lado de muitas configurações explica cada uma em detalhe.

### Conexão

![Guia Conexão](settings_connection.webp)

- Lista offline: a lista fica só neste dispositivo, sem Home Assistant.
- URL do Home Assistant e token de acesso de longa duração: a conexão com o seu servidor. Crie o token no Home Assistant, no seu perfil, em “Segurança”.

### Listas

![Guia Listas](settings_lists.webp)

- Exibição da lista: “Simples” mostra uma lista única, “Categorizado” agrupa os itens por seção na ordem da loja ativa.
- «Mostrar ícone da categoria junto ao produto»: desligado, os ícones junto aos artigos desaparecem. Em «Simples» desaparece também o símbolo de categoria junto ao campo de entrada e os novos artigos não recebem secção.
- “Novos itens”: “No topo” ou “No final”. “No topo” também coloca os novos itens no início no Home Assistant se a lista permitir reordenar, inclusive os adicionados offline. Em “Categorizado”, eles ficam em primeiro ou em último na sua seção.
- O interruptor de “Limpar concluídos” mostra ou oculta esse botão no app e nos widgets. Essas configurações também são aplicadas com “Salvar”.
- Suas listas: todas as listas de tarefas do Home Assistant, cada uma com sua loja.
- Criar e excluir listas exige o token de um administrador. Só podem ser excluídas listas da integração “Lista de tarefas local” – em outras integrações o Home Assistant removeria a integração inteira.
- «Leitura de códigos de barras»: «Mostrar botão de leitura» mostra o leitor no campo de entrada. «Procurar produtos no Open Food Facts» dá ou retira o teu consentimento. «Mostrar imagens dos produtos na lista» mostra as imagens dos produtos lidos junto aos artigos.

### Lojas

![Guia Lojas](settings_markets.webp)

- O campo de seleção escolhe qual loja você edita. O lápis muda o nome, a lixeira exclui – a última loja sempre permanece.
- Arraste as seções pela alça na ordem do seu percurso; o interruptor oculta uma seção.

![Adicionar loja](market_add.webp)

“+” adiciona uma loja: nova com a ordem padrão ou como cópia de uma loja existente, que você só ajusta.

### Dados

![Guia Dados](settings_data.webp)

- Notificações: o app reage também em segundo plano às alterações do Home Assistant.
- Histórico de produtos: a base das sugestões, mais os produtos digitalizados com as suas imagens. O botão mostra quanto espaço tudo ocupa e apaga tudo de uma vez.
- Cópia de segurança e restauro: um ficheiro encriptado com a ligação, as lojas, o histórico de produtos e os produtos digitalizados. As imagens dos produtos são incluídas a pedido; a caixa mostra o seu tamanho.

## Widgets da tela inicial

Quatro widgets levam a lista para a tela inicial: toque e segure na tela inicial → Widgets → HomeShopList. Todos mostram a lista atual do app e o tamanho pode ser ajustado.

- “Lista de compras”: lista com campo de entrada, escolha de categoria e troca de lista.
- “Lista”: apenas a lista de compras.
- “Adição rápida”: apenas o campo de entrada com escolha de categoria.
- “Troca de lista”: mostra a lista atual com o número de itens em aberto e a troca.

### Uso

- Um toque na caixa marca um item como feito ou o desmarca. “Limpar concluídos”, abaixo dos itens concluídos, remove-os após uma confirmação.
- Um toque no campo de entrada abre a entrada logo acima do widget, com sugestões do histórico de produtos. Ela fica aberta, assim você adiciona vários itens seguidos.
- O símbolo ao lado do campo escolhe a categoria dos novos itens.
- Um toque no nome da lista troca a lista. A troca vale para o app e todos os widgets.
- A casa e a seta no canto superior direito abrem o app.
- Toque em “Concluídos” para expandir os itens concluídos e recolhê-los de novo.
- Ajuste as cores e a opacidade de cada widget ao adicioná-lo ou depois, no menu do widget, se o seu launcher permitir.
- Enquanto o app está em execução, os widgets são atualizados na hora. Caso contrário, ao usá-los e a cada 30 minutos, aproximadamente.
- Para ver as alterações mais rápido, os dois widgets com a lista têm a opção “Atualização ao vivo” nas configurações: enquanto o celular está desbloqueado, as alterações aparecem em segundos. Se estiver desativada, o botão de atualizar no topo do widget recarrega a lista.
- As configurações da aba “Listas” também valem para os widgets: ícones e escolha de categoria, posição dos novos itens e “Limpar concluídos”.

## Offline

- Sem conexão você continua marcando e adicionando itens. As alterações ficam ligadas à sua lista e são enviadas assim que a conexão volta.

## O relógio (Wear OS)

![Relógio](wear.webp)

- O relógio recebe a conexão, as listas e as lojas do celular automaticamente.
- No canto superior esquerdo você muda a lista; o celular muda junto. No meio aparece o número de itens em aberto; “+” adiciona um item.
- Toque em um item para marcá-lo. “Limpar concluídos” no fim da lista remove os itens marcados. Os itens concluídos ficam recolhidos. Toque em “Concluídos” para mostrá-los.
- Sem conexão, o relógio continua com a última lista carregada; o círculo em volta do número fica laranja. As alterações são enviadas assim que a conexão volta.
- O bloco mostra o número de itens em aberto da lista atual.

### Adicionar itens

- “+” abre a entrada de texto do relógio – teclado ou voz, conforme o relógio – com seus produtos mais usados como sugestões.
- Produtos conhecidos recebem a categoria automaticamente.
- Para produtos novos você escolhe a categoria pelo ícone. Aparecem as categorias ativas na loja da lista atual, na ordem dela. ✕ adiciona o item sem categoria, “Voltar” cancela.
