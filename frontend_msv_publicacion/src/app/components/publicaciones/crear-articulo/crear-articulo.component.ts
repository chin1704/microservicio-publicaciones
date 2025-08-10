import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators, FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PublicacionService } from '../../../services/publicacion.service';
import { AuthService } from '../../../services/auth.service'; // Asume que tienes un servicio de auth
import { CreateArticuloRequest } from '../../../models/publicacion.model';

interface FiguraMetadata {
  titulo: string;
  descripcion: string;
  tipo: string;
}

@Component({
  selector: 'app-crear-articulo',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './crear-articulo.component.html'
})
export class CrearArticuloComponent implements OnInit {
  articuloForm!: FormGroup;
  palabrasClave: string[] = [];
  referenciasBibliograficas: string[] = [];
  coAutoresIds: string[] = [];
  figurasArray: FiguraMetadata[] = [];
  figuras = 0;
  submitting = false;
  error: string | null = null;
  autorPrincipalId: string | null = null;

  constructor(
    private formBuilder: FormBuilder,
    private publicacionService: PublicacionService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.initForm();
    this.obtenerUsuarioActual();
  }

  initForm() {
    this.articuloForm = this.formBuilder.group({
      titulo: ['', [Validators.required]],
      resumen: ['', [Validators.required]],
      revistaObjetivo: ['', [Validators.required]],
      seccion: ['', [Validators.required]],
      // Metadatos
      idioma: ['es', [Validators.required]],
      areaInvestigacion: ['', [Validators.required]],
      financiamiento: [''],
      institucion: ['', [Validators.required]]
    });
  }

  obtenerUsuarioActual() {
    this.authService.getCurrentUser().subscribe({
      next: (usuario) => {
        this.autorPrincipalId = usuario.id;
      },
      error: (error) => {
        console.error('Error al obtener usuario actual:', error);
        this.error = 'Error al obtener información del usuario';
      }
    });
  }

  // Gestión de palabras clave
  agregarPalabraDesdeInput(inputElement: HTMLInputElement) {
    const palabra = inputElement.value.trim();
    if (palabra && !this.palabrasClave.includes(palabra)) {
      this.palabrasClave.push(palabra);
      inputElement.value = ''; 
    }
  }

  eliminarPalabra(index: number) {
    this.palabrasClave.splice(index, 1);
  }

  // Gestión de referencias bibliográficas
  agregarReferenciaDesdeInput(inputElement: HTMLTextAreaElement) {
    const referencia = inputElement.value.trim();
    if (referencia) {
      this.referenciasBibliograficas.push(referencia);
      inputElement.value = '';
    }
  }

  eliminarReferencia(index: number) {
    this.referenciasBibliograficas.splice(index, 1);
  }

  // Gestión de co-autores
  agregarCoautorDesdeInput(inputElement: HTMLInputElement) {
    const coautorId = inputElement.value.trim();
    if (coautorId && !this.coAutoresIds.includes(coautorId)) {
      this.coAutoresIds.push(coautorId);
      inputElement.value = '';
    }
  }

  eliminarCoautor(index: number) {
    this.coAutoresIds.splice(index, 1);
  }

  // Gestión de figuras
  agregarFigura() {
    this.figurasArray.push({
      titulo: '',
      descripcion: '',
      tipo: ''
    });
    this.actualizarConteoFiguras();
  }

  eliminarFigura(index: number) {
    this.figurasArray.splice(index, 1);
    this.actualizarConteoFiguras();
  }

  actualizarConteoFiguras() {
    this.figuras = this.figurasArray.length;
  }

  // Generar metadata de figuras en el formato requerido
  generarTablaFigurasMetadata(): any {
    const metadata: any = {};
    this.figurasArray.forEach((figura, index) => {
      const key = `figura${index + 1}`;
      metadata[key] = {
        titulo: figura.titulo,
        descripcion: figura.descripcion,
        tipo: figura.tipo
      };
    });
    return metadata;
  }

  onSubmit() {
    if (this.articuloForm.valid && this.autorPrincipalId) {
      this.submitting = true;
      this.error = null;

      // Validaciones adicionales
      if (this.palabrasClave.length === 0) {
        this.error = 'Debe agregar al menos una palabra clave';
        this.submitting = false;
        return;
      }

      // Construir el objeto según la estructura JSON requerida
      const articuloData: CreateArticuloRequest = {
        titulo: this.articuloForm.get('titulo')?.value,
        resumen: this.articuloForm.get('resumen')?.value,
        autorPrincipalId: this.autorPrincipalId,
        palabrasClave: this.palabrasClave,
        revistaObjetivo: this.articuloForm.get('revistaObjetivo')?.value,
        seccion: this.articuloForm.get('seccion')?.value,
        referenciasBibliograficas: this.referenciasBibliograficas,
        figuras: this.figuras,
        tablaFigurasMetadata: this.generarTablaFigurasMetadata(),
        coAutoresIds: this.coAutoresIds,
        metadatos: {
          idioma: this.articuloForm.get('idioma')?.value,
          area_investigacion: this.articuloForm.get('areaInvestigacion')?.value,
          financiamiento: this.articuloForm.get('financiamiento')?.value || '',
          institucion: this.articuloForm.get('institucion')?.value
        },
        // Campos requeridos por la interfaz actual (valores por defecto o vacíos)
        revista: this.articuloForm.get('revistaObjetivo')?.value, // Usar el mismo valor
        volumen: 1, // Valor por defecto o agregar al formulario
        numero: 1,  // Valor por defecto o agregar al formulario
        paginaInicio: 1, // Valor por defecto o agregar al formulario
        paginaFin: 10,   // Valor por defecto o agregar al formulario
        doi: '' // Opcional
      };

      console.log('Datos a enviar:', articuloData); // Para debug

      this.publicacionService.crearArticulo(articuloData).subscribe({
        next: (articulo) => {
          // Redirigir a la lista de publicaciones o al detalle del artículo creado
          this.router.navigate(['/publicaciones']);
        },
        error: (error) => {
          this.error = error.error?.message || 'Error al crear el artículo';
          this.submitting = false;
        }
      });
    } else {
      this.error = 'Por favor complete todos los campos requeridos';
      if (!this.autorPrincipalId) {
        this.error += '. No se pudo obtener la información del usuario.';
      }
    }
  }

  volver() {
    this.router.navigate(['/publicaciones']);
  }
}