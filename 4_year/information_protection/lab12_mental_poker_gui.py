import threading
import tkinter as tk
from tkinter import ttk
from tkinter.scrolledtext import ScrolledText

from lab12_mental_poker import (
    MentalPokerProtocol,
    _best_hand_from_seven,
)


def _join_cards(cards):
    return ", ".join(str(c) for c in cards)


class MentalPokerApp(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title("Миндальный покер (Lab 12)")
        self.geometry("980x720")

        self.protocol_obj: MentalPokerProtocol | None = None
        self._worker: threading.Thread | None = None
        self._running = False

        # Входные параметры
        self.num_players_var = tk.IntVar(value=2)
        self.prime_bits_var = tk.IntVar(value=256)

        self._build_ui()

    def _build_ui(self):
        root = ttk.Frame(self)
        root.pack(fill=tk.BOTH, expand=True, padx=8, pady=8)

        # Верхняя панель управления
        ctrl = ttk.LabelFrame(root, text="Параметры")
        ctrl.pack(fill=tk.X, padx=0, pady=(0, 8))

        ttk.Label(ctrl, text="Игроков (2-6):").grid(row=0, column=0, sticky=tk.W, padx=(8, 4), pady=6)
        self.players_spin = ttk.Spinbox(ctrl, from_=2, to=6, width=5, textvariable=self.num_players_var)
        self.players_spin.grid(row=0, column=1, sticky=tk.W, pady=6)

        ttk.Label(ctrl, text="Размер простого (бит):").grid(row=0, column=2, sticky=tk.W, padx=(16, 4))
        self.bits_spin = ttk.Spinbox(ctrl, from_=64, to=2048, increment=64, width=7, textvariable=self.prime_bits_var)
        self.bits_spin.grid(row=0, column=3, sticky=tk.W)

        self.start_btn = ttk.Button(ctrl, text="Запустить протокол", command=self.start_protocol)
        self.start_btn.grid(row=0, column=4, padx=(16, 4))

        self.reset_btn = ttk.Button(ctrl, text="Сброс", command=self.reset_ui)
        self.reset_btn.grid(row=0, column=5, padx=(4, 8))

        for i in range(7):
            ctrl.grid_columnconfigure(i, weight=0)
        ctrl.grid_columnconfigure(7, weight=1)

        # Нижняя часть: слева лог, справа результаты
        body = ttk.PanedWindow(root, orient=tk.HORIZONTAL)
        body.pack(fill=tk.BOTH, expand=True)

        # Лог
        log_frame = ttk.LabelFrame(body, text="Логи протокола")
        self.log_text = ScrolledText(log_frame, wrap=tk.WORD, height=20)
        self.log_text.pack(fill=tk.BOTH, expand=True, padx=6, pady=6)
        self.log_text.configure(state=tk.DISABLED)

        # Результаты
        res_frame = ttk.LabelFrame(body, text="Результаты")
        self.results_container = ttk.Frame(res_frame)
        self.results_container.pack(fill=tk.BOTH, expand=True, padx=6, pady=6)

        # Вставить в панель
        body.add(log_frame, weight=3)
        body.add(res_frame, weight=2)

        # Нижняя строка статуса/победителя
        bottom = ttk.Frame(root)
        bottom.pack(fill=tk.X, pady=(8, 0))
        self.winner_label = ttk.Label(bottom, text="")
        self.winner_label.pack(side=tk.LEFT)

    # Управление состоянием
    def set_running(self, running: bool):
        self._running = running
        state = tk.DISABLED if running else tk.NORMAL
        for w in (self.players_spin, self.bits_spin, self.start_btn, self.reset_btn):
            try:
                w.configure(state=state)
            except tk.TclError:
                pass
        if not running:
            # Разрешаем кнопку Сброс после завершения
            try:
                self.reset_btn.configure(state=tk.NORMAL)
            except tk.TclError:
                pass

    def reset_ui(self):
        if self._running:
            return
        self.log_text.configure(state=tk.NORMAL)
        self.log_text.delete("1.0", tk.END)
        self.log_text.configure(state=tk.DISABLED)
        for child in self.results_container.winfo_children():
            child.destroy()
        self.winner_label.configure(text="")
        self.protocol_obj = None

    def append_log(self, text: str):
        self.log_text.configure(state=tk.NORMAL)
        self.log_text.insert(tk.END, text + "\n")
        self.log_text.see(tk.END)
        self.log_text.configure(state=tk.DISABLED)

    def render_log_full(self):
        if not self.protocol_obj:
            return
        self.log_text.configure(state=tk.NORMAL)
        self.log_text.delete("1.0", tk.END)
        self.log_text.insert(tk.END, "\n".join(self.protocol_obj.log))
        self.log_text.see(tk.END)
        self.log_text.configure(state=tk.DISABLED)

    def render_results(self):
        if not self.protocol_obj:
            return
        proto = self.protocol_obj

        # Очистить предыдущие
        for child in self.results_container.winfo_children():
            child.destroy()

        # Общие карты
        community_frame = ttk.LabelFrame(self.results_container, text="Общие карты (стол)")
        community_frame.pack(fill=tk.X, padx=2, pady=(0, 8))
        ttk.Label(community_frame, text=_join_cards(proto.community_cards)).pack(anchor=tk.W, padx=6, pady=4)

        # Игроки
        players_frame = ttk.Frame(self.results_container)
        players_frame.pack(fill=tk.BOTH, expand=True)

        results = []
        for player in proto.players:
            combined = player.hand + proto.community_cards
            rank, kickers, combo = _best_hand_from_seven(combined)
            results.append((player, rank, kickers, combo))

            pf = ttk.LabelFrame(players_frame, text=player.name)
            pf.pack(fill=tk.X, padx=2, pady=4)
            ttk.Label(pf, text=f"Карты: {_join_cards(player.hand)}").pack(anchor=tk.W, padx=6)
            ttk.Label(pf,
                      text=f"Лучшая: {rank.name} ({rank.value[1]}), карты: {_join_cards(combo)}, кикеры: {kickers}").pack(
                anchor=tk.W, padx=6, pady=(2, 6))

        # Определить победителя(ей)
        def _cmp(rank_a, kickers_a, rank_b, kickers_b):
            ra = rank_a.value[0]
            rb = rank_b.value[0]
            if ra != rb:
                return 1 if ra > rb else -1
            la, lb = list(kickers_a), list(kickers_b)
            maxlen = max(len(la), len(lb))
            la += [0] * (maxlen - len(la))
            lb += [0] * (maxlen - len(lb))
            if la != lb:
                return 1 if la > lb else -1
            return 0

        winner_idxs = [0] if results else []
        for i in range(1, len(results)):
            _, r_i, k_i, _ = results[i]
            _, r_w, k_w, _ = results[winner_idxs[0]]
            cmp_val = _cmp(r_i, k_i, r_w, k_w)
            if cmp_val > 0:
                winner_idxs = [i]
            elif cmp_val == 0:
                winner_idxs.append(i)

        if not results:
            self.winner_label.configure(text="")
        elif len(winner_idxs) == 1:
            winner = results[winner_idxs[0]][0]
            self.winner_label.configure(text=f"Победитель: {winner.name}")
        else:
            names = ", ".join(results[i][0].name for i in winner_idxs)
            self.winner_label.configure(text=f"Ничья между: {names}")

    # Запуск вычислений в отдельном потоке
    def start_protocol(self):
        if self._running:
            return

        # Валидация
        try:
            n = int(self.num_players_var.get())
            b = int(self.prime_bits_var.get())
        except Exception:
            self.append_log("Неверный ввод параметров.")
            return
        n = max(2, min(6, n))
        b = max(64, b)
        self.num_players_var.set(n)
        self.prime_bits_var.set(b)

        self.reset_ui()
        self.set_running(True)

        def worker():
            try:
                proto = MentalPokerProtocol(num_players=n, prime_bits=b)
                self.protocol_obj = proto
                # Этапы с промежуточным обновлением лога
                proto.setup()
                self.after(0, self.render_log_full)

                proto.encrypt_and_shuffle()
                self.after(0, self.render_log_full)

                proto.deal_cards()
                self.after(0, self.render_log_full)

                proto.deal_community_cards()
                self.after(0, self.render_log_full)

                proto.verify_protocol()
                self.after(0, self.render_log_full)

                # Отрендерить результаты
                self.after(0, self.render_results)
            except Exception as exc:
                self.after(0, lambda: self.append_log(f"Ошибка: {exc}"))
            finally:
                self.after(0, lambda: self.set_running(False))

        self._worker = threading.Thread(target=worker, daemon=True)
        self._worker.start()


def main():
    app = MentalPokerApp()
    app.mainloop()


if __name__ == "__main__":
    main()
