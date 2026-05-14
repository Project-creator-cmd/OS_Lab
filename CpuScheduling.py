import matplotlib.pyplot as plt
from collections import deque

# -------- PRINT TABLE --------
def print_table(processes, wt, tat, with_priority=False):
    if with_priority:
        print("\nPID\tAT\tBT\tPR\tWT\tTAT")
        for i in range(len(processes)):
            pid, at, bt, pr = processes[i]
            print(f"{pid}\t{at}\t{bt}\t{pr}\t{wt[i]}\t{tat[i]}")
    else:
        print("\nPID\tAT\tBT\tWT\tTAT")
        for i in range(len(processes)):
            pid, at, bt = processes[i]
            print(f"{pid}\t{at}\t{bt}\t{wt[i]}\t{tat[i]}")


# -------- PLOT GANTT CHART --------
def plot_gantt(timeline, title):
    fig, ax = plt.subplots(figsize=(12, 4))
    
    for i, task in enumerate(timeline):
        pid, start, duration = task
        ax.barh(1, duration, left=start, edgecolor='black', color=f'C{i%10}')
        ax.text(start + duration/2, 1, pid, ha='center', va='center', fontsize=10, color='black')
    
    ax.set_xlabel("Time")
    ax.set_yticks([])
    ax.set_title(title)
    ax.grid(True, axis='x')
    plt.show()


# -------- FCFS --------
def fcfs(processes):
    processes = sorted(processes, key=lambda x: x[1])   # Sort by Arrival Time
    
    current_time = 0
    wt, tat, timeline = [], [], []
    
    for pid, at, bt in processes:
        if current_time < at:
            current_time = at  # CPU idle
        
        wt.append(current_time - at)
        tat.append(wt[-1] + bt)
        
        timeline.append((pid, current_time, bt))
        current_time += bt
    
    return wt, tat, timeline


# -------- SJF Non-Preemptive --------
def sjf_non_preemptive(processes):
    n = len(processes)
    visited = [False] * n
    current_time = 0
    completed = 0
    wt = [0] * n
    tat = [0] * n
    timeline = []
    
    while completed < n:
        idx = -1
        min_bt = float('inf')
        
        for i in range(n):
            if processes[i][1] <= current_time and not visited[i]:
                if processes[i][2] < min_bt:
                    min_bt = processes[i][2]
                    idx = i
        
        if idx == -1:
            current_time += 1
            continue
        
        pid, at, bt = processes[idx]
        wt[idx] = current_time - at
        tat[idx] = wt[idx] + bt
        
        timeline.append((pid, current_time, bt))
        current_time += bt
        visited[idx] = True
        completed += 1
    
    return wt, tat, timeline


# -------- SJF Preemptive (SRTF) --------
def sjf_preemptive(processes):
    n = len(processes)
    remaining = [p[2] for p in processes]
    current_time = 0
    completed = 0
    wt = [0] * n
    tat = [0] * n
    completion = [0] * n
    timeline = []
    
    while completed < n:
        idx = -1
        min_rt = float('inf')
        
        for i in range(n):
            if processes[i][1] <= current_time and remaining[i] > 0:
                if remaining[i] < min_rt:
                    min_rt = remaining[i]
                    idx = i
        
        if idx == -1:
            current_time += 1
            continue
        
        pid = processes[idx][0]
        timeline.append((pid, current_time, 1))
        remaining[idx] -= 1
        current_time += 1
        
        if remaining[idx] == 0:
            completed += 1
            completion[idx] = current_time
            tat[idx] = completion[idx] - processes[idx][1]
            wt[idx] = tat[idx] - processes[idx][2]
    
    return wt, tat, timeline


# -------- Priority Non-Preemptive --------
def priority_non_preemptive(processes):
    n = len(processes)
    visited = [False] * n
    current_time = 0
    completed = 0
    wt = [0] * n
    tat = [0] * n
    timeline = []
    
    while completed < n:
        idx = -1
        min_pr = float('inf')
        
        for i in range(n):
            if processes[i][1] <= current_time and not visited[i]:
                if processes[i][3] < min_pr:   # Lower number = Higher priority
                    min_pr = processes[i][3]
                    idx = i
        
        if idx == -1:
            current_time += 1
            continue
        
        pid, at, bt, pr = processes[idx]
        wt[idx] = current_time - at
        tat[idx] = wt[idx] + bt
        
        timeline.append((pid, current_time, bt))
        current_time += bt
        visited[idx] = True
        completed += 1
    
    return wt, tat, timeline


# -------- Priority Preemptive --------
def priority_preemptive(processes):
    n = len(processes)
    remaining = [p[2] for p in processes]
    current_time = 0
    completed = 0
    wt = [0] * n
    tat = [0] * n
    completion = [0] * n
    timeline = []
    
    while completed < n:
        idx = -1
        min_pr = float('inf')
        
        for i in range(n):
            if processes[i][1] <= current_time and remaining[i] > 0:
                if processes[i][3] < min_pr:
                    min_pr = processes[i][3]
                    idx = i
        
        if idx == -1:
            current_time += 1
            continue
        
        pid = processes[idx][0]
        timeline.append((pid, current_time, 1))
        remaining[idx] -= 1
        current_time += 1
        
        if remaining[idx] == 0:
            completed += 1
            completion[idx] = current_time
            tat[idx] = completion[idx] - processes[idx][1]
            wt[idx] = tat[idx] - processes[idx][2]
    
    return wt, tat, timeline


# -------- Round Robin --------
def round_robin(processes, tq):
    processes = sorted(processes, key=lambda x: x[1])  # Sort by arrival time
    n = len(processes)
    queue = deque()
    remaining = [p[2] for p in processes]
    completion = [0] * n
    current_time = 0
    i = 0
    completed = 0
    timeline = []
    
    while completed < n:
        while i < n and processes[i][1] <= current_time:
            queue.append(i)
            i += 1
        
        if not queue:
            current_time += 1
            continue
        
        idx = queue.popleft()
        pid = processes[idx][0]
        exec_time = min(tq, remaining[idx])
        
        timeline.append((pid, current_time, exec_time))
        current_time += exec_time
        remaining[idx] -= exec_time
        
        while i < n and processes[i][1] <= current_time:
            queue.append(i)
            i += 1
        
        if remaining[idx] > 0:
            queue.append(idx)
        else:
            completion[idx] = current_time
            completed += 1
    
    wt = [0] * n
    tat = [0] * n
    for j in range(n):
        tat[j] = completion[j] - processes[j][1]
        wt[j] = tat[j] - processes[j][2]
    
    return wt, tat, timeline


# ====================== MAIN DRIVER ======================
print("=== CPU Scheduling Algorithms (Manual Input) ===\n")

n = int(input("Enter number of processes: "))

processes = []
print("\nEnter details for each process:")
for i in range(n):
    pid = f"P{i+1}"
    at = int(input(f"  {pid} Arrival Time (AT): "))
    bt = int(input(f"  {pid} Burst Time (BT): "))
    processes.append([pid, at, bt])

# Ask for Priority if needed
with_priority = False
if input("\nDo you want to use Priority Scheduling? (y/n): ").lower() == 'y':
    with_priority = True
    print("Enter Priority for each process (Lower number = Higher Priority):")
    for i in range(n):
        pr = int(input(f"  {processes[i][0]} Priority: "))
        processes[i].append(pr)   # Add priority to process list

print("\n1. FCFS")
print("2. SJF Non-Preemptive")
print("3. SJF Preemptive (SRTF)")
print("4. Priority Non-Preemptive")
print("5. Priority Preemptive")
print("6. Round Robin")
choice = int(input("\nEnter your choice: "))

if choice == 1:
    wt, tat, timeline = fcfs(processes)
    print_table(processes, wt, tat)
    plot_gantt(timeline, "FCFS Scheduling")

elif choice == 2:
    wt, tat, timeline = sjf_non_preemptive(processes)
    print_table(processes, wt, tat)
    plot_gantt(timeline, "SJF Non-Preemptive")

elif choice == 3:
    wt, tat, timeline = sjf_preemptive(processes)
    print_table(processes, wt, tat)
    plot_gantt(timeline, "SJF Preemptive (SRTF)")

elif choice == 4:
    if not with_priority:
        print("Error: Priority not entered!")
    else:
        wt, tat, timeline = priority_non_preemptive(processes)
        print_table(processes, wt, tat, True)
        plot_gantt(timeline, "Priority Non-Preemptive")

elif choice == 5:
    if not with_priority:
        print("Error: Priority not entered!")
    else:
        wt, tat, timeline = priority_preemptive(processes)
        print_table(processes, wt, tat, True)
        plot_gantt(timeline, "Priority Preemptive")

elif choice == 6:
    tq = int(input("Enter Time Quantum: "))
    wt, tat, timeline = round_robin(processes, tq)
    print_table(processes, wt, tat)
    plot_gantt(timeline, "Round Robin")
else:
    print("Invalid choice!")