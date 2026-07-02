import numpy as np
import matplotlib.pyplot as plt
from matplotlib.animation import FuncAnimation
from mpl_toolkits.mplot3d import Axes3D
import re

def parse_three_body_output(filename):
    """
    Parse the three-body simulation output file with AU unit support.
    
    Returns:
        metadata: dict with N (number of bodies), bodies info, and unit information
        timesteps: list of dicts with 'time' and 'particles' (each particle has x, y, z, vx, vy, vz)
    """
    with open(filename, 'r') as f:
        lines = f.readlines()
    
    # Parse metadata
    N = int(lines[0].strip().split('=')[1])
    
    bodies = []
    line_idx = 1
    for i in range(N):
        # Parse B1=(radius;mass) format
        body_line = lines[line_idx].strip()
        match = re.match(r'B\d+=\(([\d.E+-]+);([\d.E+-]+)\)', body_line)
        if match:
            radius = float(match.group(1))
            mass = float(match.group(2))
            bodies.append({'radius': radius, 'mass': mass})
            line_idx += 1
    
    # Check for unit information (Option 3 specific)
    units = 'meters'  # default
    distance_unit = 1.0
    mass_unit = 1.0
    
    while line_idx < len(lines) and not lines[line_idx].strip().startswith('t['):
        line = lines[line_idx].strip()
        if line.startswith('UNITS='):
            units = line.split('=')[1]
        elif line.startswith('DISTANCE_UNIT='):
            distance_unit = float(line.split('=')[1])
        elif line.startswith('MASS_UNIT='):
            mass_unit = float(line.split('=')[1])
        line_idx += 1
    
    metadata = {
        'N': N,
        'bodies': bodies,
        'units': units,
        'distance_unit': distance_unit,  # meters per AU
        'mass_unit': mass_unit  # kg per solar mass
    }
    
    timesteps = []
    i = line_idx  # Start from first t[] line
    
    while i < len(lines):
        line = lines[i].strip()
        
        # Parse time line
        if line.startswith('t['):
            time_match = re.match(r't\[([\d.,]+)\]', line)
            time = float(time_match.group(1).replace(',', '.'))
            particles = []
            
            # Read N particles
            for j in range(N):
                i += 1
                if i >= len(lines):
                    break
                particle_line = lines[i].strip()
                values = [float(x.replace(',', '.')) for x in particle_line.split(';') if x]
                
                if len(values) >= 6:
                    particles.append({
                        'x': values[0],
                        'y': values[1],
                        'z': values[2],
                        'vx': values[3],
                        'vy': values[4],
                        'vz': values[5]
                    })
            
            timesteps.append({
                'time': time,
                'particles': particles
            })
        
        i += 1
    
    return metadata, timesteps


def create_three_body_animation(filename, output_file='jwst_l2_animation_3d.mp4', fps=30, skip_frames=1, 
                               trail_length=100):
    """
    Create an animated visualization of the three-body simulation with AU-aware scaling.
    """
    print(f"Parsing {filename}...")
    metadata, timesteps = parse_three_body_output(filename)
    
    # Subsample timesteps if needed
    timesteps = timesteps[::skip_frames]
    
    # Determine if using AU units
    is_au = metadata['units'] == 'AU'
    unit_label = 'AU' if is_au else 'm'
    
    # Create figure with dark background
    fig = plt.figure(figsize=(14, 12), facecolor='black')
    ax = fig.add_subplot(111, projection='3d', facecolor='black')
    
    # Find bounds for consistent scaling
    all_positions = []
    for ts in timesteps:
        for p in ts['particles']:
            all_positions.append([p['x'], p['y'], p['z']])
    all_positions = np.array(all_positions)
    
    x_min, x_max = all_positions[:, 0].min(), all_positions[:, 0].max()
    y_min, y_max = all_positions[:, 1].min(), all_positions[:, 1].max()
    z_min, z_max = all_positions[:, 2].min(), all_positions[:, 2].max()
    
    # Add some padding
    padding = 0.1 * max(x_max - x_min, y_max - y_min, z_max - z_min)
    x_min, x_max = x_min - padding, x_max + padding
    y_min, y_max = y_min - padding, y_max + padding
    z_min, z_max = z_min - padding, z_max + padding
    
    # Sun (body 0): yellow/orange, larger
    # Earth (body 1): blue, medium
    # JWST (body 2): white/cyan, small but visible
    colors = ['#FDB813', '#4169E1', '#00FFFF']  # Sun (orange), Earth (blue), JWST (cyan)
    sizes = [200, 100, 50]  # Visual sizes for scatter plot (larger for AU)
    labels = ['Sun', 'Earth', 'JWST']
    
    # Initialize scatter plots for each body
    scatters = []
    for i in range(metadata['N']):
        scatter = ax.scatter([], [], [], c=colors[i], marker='o', s=sizes[i], 
                           alpha=0.9, edgecolors='white', linewidths=0.5, label=labels[i])
        scatters.append(scatter)
    
    # Initialize trail lines (only for Earth and JWST)
    trail_earth, = ax.plot([], [], [], 'b-', alpha=0.4, linewidth=1.5, label='Earth trail')
    trail_jwst, = ax.plot([], [], [], 'c-', alpha=0.4, linewidth=1.0, label='JWST trail')
    
    time_text = ax.text2D(0.05, 0.95, '', transform=ax.transAxes, fontsize=14, 
                         color='white', weight='bold')
    
    # Set labels and limits with white text
    ax.set_xlabel(f'X ({unit_label})', color='white', fontsize=12)
    ax.set_ylabel(f'Y ({unit_label})', color='white', fontsize=12)
    ax.set_zlabel(f'Z ({unit_label})', color='white', fontsize=12)
    ax.set_xlim(x_min, x_max)
    ax.set_ylim(y_min, y_max)
    ax.set_zlim(z_min, z_max)
    
    title = 'Sun-Earth-JWST System (L2 Halo Orbit)'
    if is_au:
        title += ' - Astronomical Units'
    ax.set_title(title, color='white', fontsize=16, weight='bold')
    
    # Style the axes
    ax.tick_params(colors='white', labelsize=9)
    ax.xaxis.pane.fill = False
    ax.yaxis.pane.fill = False
    ax.zaxis.pane.fill = False
    ax.grid(True, alpha=0.2, color='white')
    ax.legend(loc='upper right', fontsize=10, facecolor='black', edgecolor='white', 
             labelcolor='white', framealpha=0.8)

    # Store trail history
    trail_history = {1: [], 2: []}  # Earth and JWST indices
    
    def init():
        """Initialize animation"""
        for scatter in scatters:
            scatter._offsets3d = ([], [], [])
        trail_earth.set_data([], [])
        trail_earth.set_3d_properties([])
        trail_jwst.set_data([], [])
        trail_jwst.set_3d_properties([])
        time_text.set_text('')
        return (*scatters, trail_earth, trail_jwst, time_text)
    
    def update(frame):
        """Update animation frame"""
        ts = timesteps[frame]
        particles = ts['particles']
        
        # Update each body position
        for i, (scatter, particle) in enumerate(zip(scatters, particles)):
            scatter._offsets3d = ([particle['x']], [particle['y']], [particle['z']])
            
            # Store trail history for Earth and JWST
            if i in trail_history:
                trail_history[i].append([particle['x'], particle['y'], particle['z']])
                if len(trail_history[i]) > trail_length:
                    trail_history[i].pop(0)
        
        # Update trails
        if len(trail_history[1]) > 1:
            earth_trail = np.array(trail_history[1])
            trail_earth.set_data(earth_trail[:, 0], earth_trail[:, 1])
            trail_earth.set_3d_properties(earth_trail[:, 2])
        
        if len(trail_history[2]) > 1:
            jwst_trail = np.array(trail_history[2])
            trail_jwst.set_data(jwst_trail[:, 0], jwst_trail[:, 1])
            trail_jwst.set_3d_properties(jwst_trail[:, 2])
        
        time_text.set_text(f'Time: {ts["time"]:.3f} s | Frame: {frame}/{len(timesteps)-1}')
        
        return (*scatters, trail_earth, trail_jwst, time_text)
    
    # Create animation
    print("Creating animation...")
    anim = FuncAnimation(fig, update, init_func=init, frames=len(timesteps), 
                        interval=1000/fps, blit=False, repeat=True)
    
    # Save animation
    print(f"Saving animation to {output_file}...")
    try:
        anim.save(output_file, writer='ffmpeg', fps=fps, dpi=100)
        print(f"Animation saved successfully!")
    except Exception as e:
        print(f"Error saving animation: {e}")
        print("Trying to save as GIF instead...")
        output_file = output_file.replace('.mp4', '.gif')
        anim.save(output_file, writer='pillow', fps=fps)
        print(f"Animation saved as GIF: {output_file}")
    
    plt.show()


def create_2d_projection_animation(filename, output_file='jwst_l2_animation_2d.mp4', 
                                   fps=30, skip_frames=1, projection='xy', trail_length=100):
    """
    Create a 2D projection animation with AU-aware scaling.
    """
    print(f"Parsing {filename}...")
    metadata, timesteps = parse_three_body_output(filename)
    
    # Subsample timesteps if needed
    timesteps = timesteps[::skip_frames]
    
    # Determine if using AU units
    is_au = metadata['units'] == 'AU'
    unit_label = 'AU' if is_au else 'm'
    
    # Create figure with dark background
    fig, ax = plt.subplots(figsize=(12, 12), facecolor='black')
    ax.set_facecolor('black')
    
    # Find bounds
    all_positions = []
    for ts in timesteps:
        for p in ts['particles']:
            all_positions.append([p['x'], p['y'], p['z']])
    all_positions = np.array(all_positions)
    
    # Select projection
    if projection == 'xy':
        idx1, idx2 = 0, 1
        xlabel, ylabel = f'X ({unit_label})', f'Y ({unit_label})'
    elif projection == 'xz':
        idx1, idx2 = 0, 2
        xlabel, ylabel = f'X ({unit_label})', f'Z ({unit_label})'
    else:  # 'yz'
        idx1, idx2 = 1, 2
        xlabel, ylabel = f'Y ({unit_label})', f'Z ({unit_label})'
    
    min1, max1 = all_positions[:, idx1].min(), all_positions[:, idx1].max()
    min2, max2 = all_positions[:, idx2].min(), all_positions[:, idx2].max()
    
    # Add padding
    padding = 0.1 * max(max1 - min1, max2 - min2)
    
    # Body styling
    colors = ['#FDB813', '#4169E1', '#00FFFF']  # Sun, Earth, JWST
    sizes = [250, 120, 60]  # Larger for AU visibility
    labels = ['Sun', 'Earth', 'JWST']
    
    # Initialize scatter plots for each body
    scatters = []
    for i in range(metadata['N']):
        scatter = ax.scatter([], [], c=colors[i], marker='o', s=sizes[i], 
                           alpha=0.9, edgecolors='white', linewidths=1, label=labels[i])
        scatters.append(scatter)
    
    # Initialize trail lines
    trail_earth, = ax.plot([], [], 'b-', alpha=0.5, linewidth=2, label='Earth trail')
    trail_jwst, = ax.plot([], [], 'c-', alpha=0.5, linewidth=1.5, label='JWST trail')
    
    time_text = ax.text(0.05, 0.95, '', transform=ax.transAxes, 
                       fontsize=14, verticalalignment='top', color='white', weight='bold')
    
    ax.set_xlabel(xlabel, color='white', fontsize=13)
    ax.set_ylabel(ylabel, color='white', fontsize=13)
    ax.set_xlim(min1 - padding, max1 + padding)
    ax.set_ylim(min2 - padding, max2 + padding)
    ax.set_aspect('equal')
    ax.grid(True, alpha=0.2, color='white')
    
    title = f'Sun-Earth-JWST System - {projection.upper()} Projection'
    if is_au:
        title += ' (AU)'
    ax.set_title(title, color='white', fontsize=16, weight='bold')
    ax.tick_params(colors='white', labelsize=10)
    ax.legend(loc='upper right', fontsize=11, facecolor='black', edgecolor='white',
             labelcolor='white', framealpha=0.8)
    
    # Store trail history
    trail_history = {1: [], 2: []}  # Earth and JWST
    
    def init():
        for scatter in scatters:
            scatter.set_offsets(np.empty((0, 2)))
        trail_earth.set_data([], [])
        trail_jwst.set_data([], [])
        time_text.set_text('')
        return (*scatters, trail_earth, trail_jwst, time_text)
    
    def update(frame):
        ts = timesteps[frame]
        particles = ts['particles']

        # Update each body
        for i, (scatter, particle) in enumerate(zip(scatters, particles)):
            if projection == 'xy':
                pos = [[particle['x'], particle['y']]]
            elif projection == 'xz':
                pos = [[particle['x'], particle['z']]]
            else:  # 'yz'
                pos = [[particle['y'], particle['z']]]
            
            scatter.set_offsets(pos)
            
            # Store trail history
            if i in trail_history:
                trail_history[i].append(pos[0])
                if len(trail_history[i]) > trail_length:
                    trail_history[i].pop(0)
        
        # Update trails
        if len(trail_history[1]) > 1:
            earth_trail = np.array(trail_history[1])
            trail_earth.set_data(earth_trail[:, 0], earth_trail[:, 1])
        
        if len(trail_history[2]) > 1:
            jwst_trail = np.array(trail_history[2])
            trail_jwst.set_data(jwst_trail[:, 0], jwst_trail[:, 1])
        
        time_text.set_text(f'Time: {ts["time"]:.3f} s | Frame: {frame}/{len(timesteps)-1}')
        
        return (*scatters, trail_earth, trail_jwst, time_text)
    
    # Create animation
    print("Creating animation...")
    anim = FuncAnimation(fig, update, init_func=init, frames=len(timesteps),
                        interval=1000/fps, blit=False, repeat=True)
    
    # Save animation
    print(f"Saving animation to {output_file}...")
    try:
        anim.save(output_file, writer='ffmpeg', fps=fps, dpi=100)
        print(f"Animation saved successfully!")
    except Exception as e:
        print(f"Error saving animation: {e}")
        print("Trying to save as GIF instead...")
        output_file = output_file.replace('.mp4', '.gif')
        anim.save(output_file, writer='pillow', fps=fps)
        print(f"Animation saved as GIF: {output_file}")
    
    plt.show()


if __name__ == "__main__":
    import sys
    
    # Default parameters
    input_file = "out/output3.txt"
    skip_frames = 2  # Only plot every 2 frames for faster animation
    fps = 50
    animation_type = 'xy'  # '3d', 'xy', 'xz', or 'yz'
    trail_length = 200  # Number of points in trail (adjust for visibility)
    
    # Parse command line arguments
    if len(sys.argv) > 1:
        input_file = sys.argv[1]
    if len(sys.argv) > 2:
        skip_frames = int(sys.argv[2])
    if len(sys.argv) > 3:
        fps = int(sys.argv[3])
    if len(sys.argv) > 4:
        animation_type = sys.argv[4]
    if len(sys.argv) > 5:
        trail_length = int(sys.argv[5])
    
    print("=" * 60)
    print("JWST L2 HALO ORBIT VISUALIZATION (Option 3 - AU Units)")
    print("=" * 60)
    print(f"Input file: {input_file}")
    print(f"Skip frames: {skip_frames}")
    print(f"FPS: {fps}")
    print(f"Animation type: {animation_type}")
    print(f"Trail length: {trail_length}")
    print("=" * 60)
    
    if animation_type == '3d':
        create_three_body_animation(input_file, 'jwst_l2_animation_3d_au.mp4', fps, skip_frames, trail_length)
    elif animation_type in ['xy', 'xz', 'yz']:
        create_2d_projection_animation(input_file, f'jwst_l2_animation_{animation_type}_au.mp4', 
                                      fps, skip_frames, animation_type, trail_length)
    else:
        print(f"Unknown animation type: {animation_type}")
        print("Valid options: 3d, xy, xz, yz")
        print("\nUsage: python visualizator3.py [input_file] [skip_frames] [fps] [animation_type] [trail_length]")
        print("Example: python visualizator3.py out/output3.txt 2 50 xy 200")
