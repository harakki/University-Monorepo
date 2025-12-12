"""
Протокол доказательства с нулевым знанием (ZKP) для задачи «Гамильтонов цикл».

ТЕОРИЯ:
Протокол позволяет Доказывающему (Prover) убедить Проверяющего (Verifier),
что он знает гамильтонов цикл в графе G, НЕ РАСКРЫВАЯ сам цикл.

АЛГОРИТМ ПРОТОКОЛА (один раунд):

1. COMMITMENT (Обязательство):
   - Prover генерирует случайную перестановку \\pi вершин графа G
   - Применяет \\pi к графу G, получая изоморфный граф H = \\pi(G)
   - Для каждого возможного ребра создает криптографическое обязательство
     (SHA-256 хеш с секретным nonce)
   - Отправляет H и обязательства Verifier

2. CHALLENGE (Вызов):
   - Verifier случайно выбирает бит b \\in {0, 1}

3. RESPONSE (Ответ):
   - Если b = 0: Prover раскрывает перестановку \\pi
     -> Verifier проверяет, что H = \\pi(G) (изоморфизм)
   - Если b = 1: Prover раскрывает гамильтонов цикл в H
     -> Verifier проверяет корректность цикла

СВОЙСТВА ПРОТОКОЛА:
- Полнота: честный Prover всегда проходит проверку
- Корректность: мошенник не может ответить на оба типа вызовов одновременно
- Нулевое знание: Verifier не узнает цикл в исходном графе G

Протокол повторяется k раз -> вероятность обмана = (1/2)^k
"""

import hashlib
import random
import secrets
from typing import Dict, List, Tuple

from graph import Graph

# ============================================================================
# КРИПТО-ОБЯЗАТЕЛЬСТВА
# ============================================================================


def commit(data: bytes, nonce: bytes) -> bytes:
    """Создать обязательство: H(nonce || data)."""
    return hashlib.sha256(nonce + data).digest()


def verify(commitment: bytes, data: bytes, nonce: bytes) -> bool:
    """Проверить обязательство."""
    return commit(data, nonce) == commitment


# ============================================================================
# ДОКАЗЫВАЮЩИЙ (PROVER)
# ============================================================================


class Prover:
    """
    Prover знает гамильтонов цикл в графе G и доказывает это знание,
    не раскрывая сам цикл.
    """

    def __init__(self, graph: Graph, cycle: List[int]):
        self.graph = graph
        self.cycle = cycle
        # Данные текущего раунда
        self._perm = None  # перестановка \\pi
        self._h = None  # изоморфный граф H = \\pi(G)
        self._cycle_h = None  # цикл в H
        self._commitments = {}  # (i,j) -> (commitment, nonce, edge_exists)

    def commitment_phase(self) -> Tuple[Graph, Dict[Tuple[int, int], bytes]]:
        """
        Фаза 1: создать изоморфный граф H и обязательства.
        Возвращает (H, публичные_обязательства).
        """
        n = self.graph.n

        # Сгенерировать случайную перестановку
        self._perm = list(range(n))
        random.shuffle(self._perm)

        # H = \\pi(G): применить перестановку к графу
        self._h = Graph(n)
        for u, v in self.graph.edges:
            self._h.add_edge(self._perm[u], self._perm[v])

        # Цикл в H = \\pi(цикл в G)
        self._cycle_h = [self._perm[v] for v in self.cycle]

        # Создать обязательства для всех комбинаций вершин
        # () -> (commitment, nonce, edge_exists)
        self._commitments = {}
        public = {}
        for i in range(n):
            for j in range(i + 1, n):
                exists = self._h.has_edge(i, j)
                nonce = secrets.token_bytes(32)
                data = b"\x01" if exists else b"\x00"
                c = commit(data, nonce)
                self._commitments[(i, j)] = (c, nonce, exists)
                public[(i, j)] = c

        return self._h, public

    def response_phase(self, challenge_bit: int) -> dict:
        """
        Фаза 3: ответить на вызов Verifier.

        Если b=0: раскрыть перестановку и все обязательства
        Если b=1: раскрыть только гамильтонов цикл в H и его обязательства
        """
        if challenge_bit == 0:
            # Раскрыть изоморфизм
            revealed = {k: (v[1], v[2]) for k, v in self._commitments.items()}
            return {"bit": 0, "perm": self._perm, "revealed": revealed}
        else:
            # Раскрыть гамильтонов цикл в H
            revealed = {}
            n = len(self._cycle_h)
            for i in range(n):
                u, v = self._cycle_h[i], self._cycle_h[(i + 1) % n]
                if u > v:
                    u, v = v, u
                c, nonce, exists = self._commitments[(u, v)]
                revealed[(u, v)] = (nonce, exists)
            return {"bit": 1, "cycle": self._cycle_h, "revealed": revealed}


# ============================================================================
# ПРОВЕРЯЮЩИЙ (VERIFIER)
# ============================================================================


class Verifier:
    """
    Verifier проверяет доказательство, не узнавая сам цикл.
    """

    def __init__(self, graph: Graph):
        self.graph = graph
        self._h = None
        self._commitments = {}

    def receive_commitment(self, h: Graph, commitments: Dict[Tuple[int, int], bytes]):
        """Получить обязательство от Prover."""
        self._h = h
        self._commitments = commitments

    def generate_challenge(self) -> int:
        """Сгенерировать случайный вызов b \\in {0, 1}."""
        return secrets.randbelow(2)

    def verify_response(self, response: dict) -> Tuple[bool, str]:
        """Проверить ответ Prover."""
        if response["bit"] == 0:
            return self._verify_isomorphism(response)
        else:
            return self._verify_cycle(response)

    def _verify_isomorphism(self, response: dict) -> Tuple[bool, str]:
        """Проверить, что H = \\pi(G)."""
        perm = response["perm"]
        revealed = response["revealed"]
        n = self.graph.n

        # Проверка корректности перестановки
        if set(perm) != set(range(n)):
            return False, "Некорректная перестановка"

        # Проверка всех обязательств
        for (i, j), (nonce, exists) in revealed.items():
            data = b"\x01" if exists else b"\x00"
            if not verify(self._commitments[(i, j)], data, nonce):
                return False, f"Некорректное обязательство ({i},{j})"

        # Проверка: каждое ребро G отображается в ребро H
        for u, v in self.graph.edges:
            pu, pv = perm[u], perm[v]
            if pu > pv:
                pu, pv = pv, pu
            if not revealed[(pu, pv)][1]:
                return False, f"Ребро ({u + 1},{v + 1}) не отображается в H"

        # Проверка: нет лишних ребер в H
        inv = [0] * n
        for i, p in enumerate(perm):
            inv[p] = i
        for (i, j), (_, exists) in revealed.items():
            if exists and not self.graph.has_edge(inv[i], inv[j]):
                return False, f"Лишнее ребро ({i},{j}) в H"

        return True, "Изоморфизм подтвержден"

    def _verify_cycle(self, response: dict) -> Tuple[bool, str]:
        """Проверить гамильтонов цикл в H."""
        cycle = response["cycle"]
        revealed = response["revealed"]
        n = self.graph.n

        # Проверка: цикл содержит все n вершин ровно по одному разу
        if len(cycle) != n or len(set(cycle)) != n:
            return False, "Некорректный цикл"

        # Проверка: все ребра цикла существуют (через обязательства)
        for i in range(n):
            u, v = cycle[i], cycle[(i + 1) % n]
            if u > v:
                u, v = v, u
            nonce, exists = revealed[(u, v)]
            data = b"\x01" if exists else b"\x00"
            if not verify(self._commitments[(u, v)], data, nonce):
                return False, f"Некорректное обязательство ({u},{v})"
            if not exists:
                return False, f"Ребро ({u},{v}) не существует"

        return True, "Гамильтонов цикл подтвержден"


# ============================================================================
# ЗАПУСК ПРОТОКОЛА
# ============================================================================


def run_zkp_protocol(graph: Graph, cycle: List[int], num_rounds: int = 10):
    """
    Запустить ZKP протокол для гамильтонова цикла.

    Prover доказывает знание цикла за num_rounds раундов.
    Вероятность успешного обмана: (1/2)^num_rounds.
    """
    # Проверка корректности цикла
    valid, err = graph.verify_cycle(cycle)
    if not valid:
        raise ValueError(f"Некорректный цикл: {err}")

    prover = Prover(graph, cycle)
    verifier = Verifier(graph)

    print("ПРОТОКОЛ ДОКАЗАТЕЛЬСТВА С НУЛЕВЫМ ЗНАНИЕМ НА ГАМИЛЬТОНОВОМ ЦИКЛЕ")
    print()
    print(f"Граф: {graph.n} вершин, {graph.m} ребер")
    print(f"Раундов: {num_rounds}")

    success_count = 0

    for r in range(1, num_rounds + 1):
        print(f"\n### Раунд {r}/{num_rounds} ###")

        # Фаза 1. Commitment
        h, commitments = prover.commitment_phase()
        verifier.receive_commitment(h, commitments)
        print(f"  [Prover]   Создал граф H, отправил {len(commitments)} обязательств")

        # Фаза 2. Challenge
        bit = verifier.generate_challenge()
        print(f"  [Verifier] Вызов: b = {bit}")

        # Фаза 3. Response
        response = prover.response_phase(bit)
        if bit == 0:
            print(f"  [Prover]   Раскрывает перестановку \\pi")
        else:
            print(f"  [Prover]   Раскрывает цикл в H")

        # Проверка
        ok, msg = verifier.verify_response(response)
        status = "+" if ok else "-"
        print(f"  [Verifier] {status} {msg}")

        if ok:
            success_count += 1

    # Итог
    prob = 2 ** (-success_count) if success_count > 0 else 1.0
    print()
    print("РЕЗУЛЬТАТ")
    print()
    print(f"Успешных раундов: {success_count}/{num_rounds}")
    print(f"Вероятность обмана: 2^(-{success_count}) ≈ {prob:.2e}")

    if success_count == num_rounds:
        print("! Prover доказал знание гамильтонова цикла")
    else:
        print("! Протокол провален")

    return success_count == num_rounds
