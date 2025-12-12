from typing import List, Optional, Set, Tuple


class Graph:
    """Неориентированный граф, хранящий рёбра в виде множества пар (u, v), где u < v."""

    def __init__(self, n: int):
        self.n = n  # количество вершин
        self.m = 0  # количество рёбер
        self.edges: Set[Tuple[int, int]] = set()

    def add_edge(self, u: int, v: int) -> bool:
        """Добавить ребро (u, v). Возвращает True, если ребро добавлено."""
        if u == v:
            return False
        if u > v:
            u, v = v, u
        if (u, v) in self.edges:
            return False
        self.edges.add((u, v))
        self.m += 1
        return True

    def has_edge(self, u: int, v: int) -> bool:
        """Проверить наличие ребра (u, v)."""
        if u > v:
            u, v = v, u
        return (u, v) in self.edges

    @staticmethod
    def from_file(filepath: str) -> 'Graph':
        """
        Загрузить граф из файла.
        Формат: первая строка — n m, следующие m строк — рёбра.
        """
        with open(filepath, 'r') as f:
            n, m = map(int, f.readline().split())
            graph = Graph(n)
            for _ in range(m):
                u, v = map(int, f.readline().split())
                graph.add_edge(u - 1, v - 1)
        return graph

    @staticmethod
    def load_cycle(filepath: str) -> List[int]:
        """Загрузить гамильтонов цикл из файла."""
        with open(filepath, 'r') as f:
            return [int(x) - 1 for x in f.read().split()]

    def verify_cycle(self, cycle: List[int]) -> Tuple[bool, Optional[str]]:
        """Проверить корректность гамильтонова цикла."""
        if len(cycle) != self.n:
            return False, f"Цикл должен содержать {self.n} вершин"
        if len(set(cycle)) != self.n:
            return False, "Цикл содержит повторяющиеся вершины"
        for i in range(self.n):
            if not self.has_edge(cycle[i], cycle[(i + 1) % self.n]):
                return False, f"Нет ребра между {cycle[i] + 1} и {cycle[(i + 1) % self.n] + 1}"
        return True, None
