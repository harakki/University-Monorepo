import random
from typing import List, Tuple

from graph import Graph


def generate_graph_with_cycle(n: int, extra_edges: int = 0) -> Tuple[Graph, List[int]]:
    """
    Сгенерировать граф с гамильтоновым циклом.

    Алгоритм:
    1. Создать случайную перестановку вершин - гамильтонов цикл
    2. Добавить ребра цикла в граф
    3. Добавить дополнительные случайные ребра
    """
    cycle = list(range(n))
    random.shuffle(cycle)

    graph = Graph(n)
    # Добавить ребра гамильтонова цикла
    for i in range(n):
        graph.add_edge(cycle[i], cycle[(i + 1) % n])

    # Добавить дополнительные ребра для усложнения графа
    for _ in range(extra_edges * 10):
        if graph.m >= n + extra_edges:
            break
        graph.add_edge(random.randint(0, n - 1), random.randint(0, n - 1))

    return graph, cycle


def save_graph(graph: Graph, filepath: str):
    """Сохранить граф в файл."""
    with open(filepath, "w") as f:
        f.write(f"{graph.n} {graph.m}\n")
        for u, v in sorted(graph.edges):
            f.write(f"{u + 1} {v + 1}\n")


def save_cycle(cycle: List[int], filepath: str):
    """Сохранить цикл в файл."""
    with open(filepath, "w") as f:
        f.write(" ".join(str(v + 1) for v in cycle) + "\n")
