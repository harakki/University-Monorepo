import os

from graph import Graph
from hamiltonian import generate_graph_with_cycle, save_cycle, save_graph
from zkp_hamiltonian import run_zkp_protocol


def demo_mode(n: int = 8, extra: int = 5, rounds: int = 10):
    """Демо с автоматически сгенерированным графом."""
    print(f"\nГенерация графа с {n} вершинами...")
    graph, cycle = generate_graph_with_cycle(n, extra)
    print(f"Граф: {graph.n} вершин, {graph.m} рёбер")
    print(f"Цикл: {' -> '.join(str(v + 1) for v in cycle)} -> {cycle[0] + 1}")
    print()
    run_zkp_protocol(graph, cycle, rounds)


def file_mode(graph_file: str, cycle_file: str, rounds: int = 10):
    """Загрузка графа и цикла из файлов."""
    print(f"\nЗагрузка графа: {graph_file}")
    graph = Graph.from_file(graph_file)
    print(f"Граф: {graph.n} вершин, {graph.m} рёбер")

    print(f"Загрузка цикла: {cycle_file}")
    cycle = Graph.load_cycle(cycle_file)
    print(f"Цикл: {' -> '.join(str(v + 1) for v in cycle)} -> {cycle[0] + 1}")
    print()
    run_zkp_protocol(graph, cycle, rounds)


def generate_mode(n: int, extra: int, graph_out: str, cycle_out: str):
    """Генерация и сохранение графа с циклом."""
    print(f"\nГенерация графа с {n} вершинами...")
    graph, cycle = generate_graph_with_cycle(n, extra)
    save_graph(graph, graph_out)
    save_cycle(cycle, cycle_out)
    print(f"Граф сохранён: {graph_out}")
    print(f"Цикл сохранён: {cycle_out}")
    print(f"Цикл: {' -> '.join(str(v + 1) for v in cycle)} -> {cycle[0] + 1}")


def main():
    print("ZKP ПРОТОКОЛ ДЛЯ ГАМИЛЬТОНОВА ЦИКЛА")
    print()
    print("1. Демо (автогенерация графа)")
    print("2. Загрузить из файла")
    print("3. Сгенерировать и сохранить")
    print("4. Выход")

    while True:
        try:
            choice = input("\n> ").strip()
        except (EOFError, KeyboardInterrupt):
            return

        if choice == "1":
            try:
                n = int(input("Вершин [8]: ").strip() or "8")
                extra = int(input("Доп. рёбер [5]: ").strip() or "5")
                rounds = int(input("Раундов [10]: ").strip() or "10")
            except ValueError:
                n, extra, rounds = 8, 5, 10
            demo_mode(max(3, n), max(0, extra), max(1, rounds))
            break

        elif choice == "2":
            gf = input("Файл графа\n> ").strip()
            cf = input("Файл цикла\n> ").strip()
            if not os.path.exists(gf) or not os.path.exists(cf):
                print("Файл не найден!")
                continue
            rounds = int(input("Раундов [10]: ").strip() or "10")
            file_mode(gf, cf, rounds)
            break

        elif choice == "3":
            try:
                n = int(input("Вершин: ").strip())
                extra = int(input("Доп. рёбер [0]: ").strip() or "0")
            except ValueError:
                print("Ошибка ввода!")
                continue
            gf = input("Файл графа [graph.txt]: ").strip() or "graph.txt"
            cf = input("Файл цикла [cycle.txt]: ").strip() or "cycle.txt"
            generate_mode(max(3, n), max(0, extra), gf, cf)
            break

        elif choice == "4":
            return


if __name__ == "__main__":
    main()
