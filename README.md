# Clustering Coefficient (NA) para Gephi Desktop

O plugin acrescenta a métrica **Clustering Coefficient (NA)** ao painel **Estatísticas**. Ela calcula o coeficiente de agrupamento local de cada nó da rede visível. Um nó com menos de dois vizinhos distintos recebe `NA`. Um nó com dois ou mais vizinhos sem ligações entre si recebe `0.0`.

O mesmo instalador atende às versões 0.10.1, 0.11.3 e 0.11.4 do Gephi Desktop.

[Baixar o instalador para Gephi (.nbm)](dist/clustering-na.nbm?raw=true)

## Instalação e uso

1. No Gephi Desktop, abra **Tools → Plugins → Downloaded → Add Plugins…**.
2. Selecione o instalador `.nbm`, clique em **Install** e conclua a instalação. Reinicie o Gephi se ele solicitar.
3. Abra o projeto e execute **Statistics → Clustering Coefficient (NA)**.
4. Em **Data Laboratory → Nodes**, consulte as colunas abaixo. Depois de editar as arestas ou mudar um filtro, execute a mesma métrica para atualizar os resultados.

| Coluna | Como usar |
| --- | --- |
| Clustering Coefficient (NA) | Exibição ou exportação com o texto `NA` para os nós em que o coeficiente é indefinido. |
| Clustering Coefficient (numeric) | Cálculos, ordenação numérica e cores por valor. Os coeficientes são números e os valores indefinidos ficam vazios. |

O relatório apresenta a média sobre todos os nós com pelo menos dois vizinhos, inclusive os que têm coeficiente zero. Se nenhum nó satisfizer esse critério, a média aparece como `NA`.

## Convenções

- **Rede não direcionada.** O coeficiente é a fração dos pares de vizinhos que estão ligados entre si.
- **Rede direcionada.** Entradas e saídas formam o conjunto de vizinhos. Para um nó com *k* vizinhos, o coeficiente é o número de arcos existentes entre esses vizinhos dividido por *k(k − 1)*. Cada direção conta uma vez.
- **Rede mista.** Cada aresta sem direção equivale a dois arcos de sentidos opostos. A direção é detectada a partir do grafo visível.
- A métrica usa a presença das ligações, ignora os pesos e os laços do nó consigo mesmo e conta uma vez as arestas repetidas no mesmo sentido.
- As duas colunas refletem a última execução. Se um nó estiver oculto pelo filtro, ambas as células ficam vazias. Se estiver visível e tiver menos de dois vizinhos na rede filtrada, a coluna de exibição mostra `NA`.

## Exemplo rápido

Na rede não direcionada A—B—C, o resultado é A = `NA`, B = `0.0`, C = `NA`. Acrescente a aresta A—C e execute a métrica de novo. Os três resultados passam a `1.0`.

## Compilar e testar

Use um JDK 17 completo ou posterior, Python 3 e o JAR oficial `gephi-toolkit-0.11.3-all.jar`. A partir da pasta deste projeto, execute o comando abaixo. Ele testa o cálculo, verifica a integração com o Gephi e grava o instalador em `dist/clustering-na.nbm`.

```sh
python3 build.py /caminho/gephi-toolkit-0.11.3-all.jar --test
```

[Gephi Toolkit 0.11.3](https://github.com/gephi/gephi-toolkit/releases/tag/v0.11.3)
