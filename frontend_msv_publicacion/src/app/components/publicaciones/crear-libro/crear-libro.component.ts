import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators, FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PublicacionService } from '../../../services/publicacion.service';
import { AuthService } from '../../../services/auth.service';
import { CreateLibroRequest } from '../../../models/publicacion.model';

interface Capitulo {
  numero: number;
  titulo: string;
  pagina_inicio: number;
  pagina_fin: number;
  resumen: string;
}

@Component({
  selector: 'app-crear-libro',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './crear-libro.component.html'
})
export class CrearLibroComponent implements OnInit {
  libroForm!: FormGroup;
  palabrasClave: string[] = [];
  coAutoresIds: string[] = [];
  capitulos: Capitulo[] = [];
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
    this.libroForm = this.formBuilder.group({
      titulo: ['', [Validators.required, Validators.minLength(3)]],
      resumen: ['', [Validators.required, Validators.minLength(10)]],
      editorial: ['', [Validators.required]],
      isbn: ['', [Validators.required, this.isbnValidator]],
      numeroPaginas: ['', [Validators.required, Validators.min(1)]],
      edicion: ['', [Validators.required]],
      // Metadatos
      idioma: ['es', [Validators.required]],
      areaInvestigacion: ['', [Validators.required]],
      fechaPublicacion: [''],
      formato: [''],
      precio: ['', [Validators.min(0)]],
      categoria: ['']
    });
  }

  // Validador personalizado para ISBN
  isbnValidator(control: any) {
    const isbn = control.value;
    if (!isbn) return null;
    
    // Remover guiones y espacios
    const cleanIsbn = isbn.replace(/[-\s]/g, '');
    
    // Verificar longitud (10 o 13 dígitos)
    if (cleanIsbn.length !== 10 && cleanIsbn.length !== 13) {
      return { invalidIsbn: true };
    }
    
    // Verificar que solo contenga números (excepto último carácter que puede ser X en ISBN-10)
    const isValidFormat = /^\d{9}[\dX]$/.test(cleanIsbn) || /^\d{13}$/.test(cleanIsbn);
    if (!isValidFormat) {
      return { invalidIsbn: true };
    }
    
    return null;
  }

  // Validador para UUID
  isValidUUID(uuid: string): boolean {
    const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;
    return uuidRegex.test(uuid);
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
    const palabra = inputElement.value.trim().toLowerCase();
    if (palabra && !this.palabrasClave.includes(palabra)) {
      this.palabrasClave.push(palabra);
      inputElement.value = '';
    }
  }

  eliminarPalabra(index: number) {
    this.palabrasClave.splice(index, 1);
  }

  // Gestión de co-autores con validación UUID
  agregarCoautorDesdeInput(inputElement: HTMLInputElement) {
    const coautorId = inputElement.value.trim();
    if (coautorId && !this.coAutoresIds.includes(coautorId)) {
      if (this.isValidUUID(coautorId)) {
        this.coAutoresIds.push(coautorId);
        inputElement.value = '';
        this.error = null; // Limpiar error previo
      } else {
        this.error = `El ID del co-autor debe ser un UUID válido con formato: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
        Ejemplo: 456e7890-e89b-12d3-a456-426614174001`;
      }
    } else if (coautorId && this.coAutoresIds.includes(coautorId)) {
      this.error = 'Este co-autor ya ha sido agregado';
    }
  }

  eliminarCoautor(index: number) {
    this.coAutoresIds.splice(index, 1);
    this.error = null; // Limpiar error al eliminar co-autor
  }

  // Gestión de capítulos
  agregarCapitulo() {
    const nuevoNumero = this.capitulos.length + 1;
    const ultimaPagina = this.capitulos.length > 0 ? 
      Math.max(...this.capitulos.map(c => c.pagina_fin)) : 0;
    
    this.capitulos.push({
      numero: nuevoNumero,
      titulo: '',
      pagina_inicio: ultimaPagina + 1,
      pagina_fin: ultimaPagina + 1,
      resumen: ''
    });
  }

  eliminarCapitulo(index: number) {
    this.capitulos.splice(index, 1);
    // Renumerar capítulos
    this.capitulos.forEach((capitulo, i) => {
      capitulo.numero = i + 1;
    });
  }

  // Validar capítulos
  validarCapitulos(): string | null {
    for (let i = 0; i < this.capitulos.length; i++) {
      const capitulo = this.capitulos[i];
      
      if (!capitulo.titulo.trim()) {
        return `El capítulo ${i + 1} debe tener un título`;
      }
      
      if (capitulo.pagina_inicio <= 0 || capitulo.pagina_fin <= 0) {
        return `Las páginas del capítulo ${i + 1} deben ser mayores a 0`;
      }
      
      if (capitulo.pagina_inicio > capitulo.pagina_fin) {
        return `En el capítulo ${i + 1}, la página de inicio no puede ser mayor a la página final`;
      }
    }
    
    return null;
  }

  onSubmit() {
    if (this.libroForm.valid && this.autorPrincipalId) {
      this.submitting = true;
      this.error = null;

      // Validaciones adicionales
      if (this.palabrasClave.length === 0) {
        this.error = 'Debe agregar al menos una palabra clave';
        this.submitting = false;
        return;
      }

      // Validar que todos los co-autores sean UUIDs válidos
      if (this.coAutoresIds.length > 0) {
        const invalidCoAuthors = this.coAutoresIds.filter(id => !this.isValidUUID(id));
        if (invalidCoAuthors.length > 0) {
          this.error = `Los siguientes co-autores tienen IDs inválidos: ${invalidCoAuthors.join(', ')}. Deben ser UUIDs válidos.`;
          this.submitting = false;
          return;
        }
      }

      // Validar capítulos si existen
      if (this.capitulos.length > 0) {
        const errorCapitulos = this.validarCapitulos();
        if (errorCapitulos) {
          this.error = errorCapitulos;
          this.submitting = false;
          return;
        }
      }

      // Construir el objeto según la estructura JSON requerida (SIN el campo 'tipo')
      const libroData: CreateLibroRequest = {
        titulo: this.libroForm.get('titulo')?.value.trim(),
        resumen: this.libroForm.get('resumen')?.value.trim(),
        autorPrincipalId: this.autorPrincipalId,
        palabrasClave: this.palabrasClave,
        isbn: this.libroForm.get('isbn')?.value.replace(/[-\s]/g, ''), // Limpiar ISBN
        numeroPaginas: parseInt(this.libroForm.get('numeroPaginas')?.value),
        edicion: this.libroForm.get('edicion')?.value.trim(),
        capitulos: this.capitulos.length > 0 ? this.capitulos : [],
        coAutoresIds: this.coAutoresIds, // Solo incluir si hay co-autores válidos
        metadatos: {
          idioma: this.libroForm.get('idioma')?.value,
          area_investigacion: this.libroForm.get('areaInvestigacion')?.value.trim(),
          editorial: this.libroForm.get('editorial')?.value.trim(),
          fecha_publicacion: this.libroForm.get('fechaPublicacion')?.value || undefined,
          formato: this.libroForm.get('formato')?.value || undefined,
          precio: this.libroForm.get('precio')?.value ? 
            parseFloat(this.libroForm.get('precio')?.value).toFixed(2) : undefined,
          categoria: this.libroForm.get('categoria')?.value?.trim() || undefined
        }
      };

      // Remover campos undefined/vacíos para evitar problemas en el backend
      // Solo incluir coAutoresIds si hay UUIDs válidos
      if (libroData.coAutoresIds.length === 0) {
        delete (libroData as any).coAutoresIds;
      } else {
        // Validar que todos los coAutoresIds sean UUIDs válidos antes de enviar
        const invalidCoAuthors = libroData.coAutoresIds.filter(id => !this.isValidUUID(id));
        if (invalidCoAuthors.length > 0) {
          this.error = `Los siguientes co-autores tienen IDs inválidos: ${invalidCoAuthors.join(', ')}`;
          this.submitting = false;
          return;
        }
      }
      
      if (!libroData.metadatos.fecha_publicacion) {
        delete libroData.metadatos.fecha_publicacion;
      }
      
      if (!libroData.metadatos.formato) {
        delete libroData.metadatos.formato;
      }
      
      if (!libroData.metadatos.precio) {
        delete libroData.metadatos.precio;
      }
      
      if (!libroData.metadatos.categoria) {
        delete libroData.metadatos.categoria;
      }

      console.log('Datos a enviar:', JSON.stringify(libroData, null, 2)); // Para debug

      this.publicacionService.crearLibro(libroData).subscribe({
        next: (libro) => {
          console.log('Libro creado exitosamente:', libro);
          // Redirigir a la lista de publicaciones
          this.router.navigate(['/publicaciones']);
        },
        error: (error) => {
          console.error('Error completo:', error);
          
          // Manejo de errores más específico
          if (error.status === 400) {
            this.error = error.error?.message || 
              'Datos inválidos. Verifique que todos los campos estén correctos.';
          } else if (error.status === 401) {
            this.error = 'No está autorizado para realizar esta acción.';
          } else if (error.status === 500) {
            this.error = 'Error interno del servidor. Intente nuevamente.';
          } else {
            this.error = 'Error al crear el libro. Verifique su conexión e intente nuevamente.';
          }
          
          this.submitting = false;
        }
      });
    } else {
      // Identificar campos específicos que faltan
      const camposRequeridos = [];
      
      if (!this.libroForm.get('titulo')?.valid) camposRequeridos.push('Título');
      if (!this.libroForm.get('resumen')?.valid) camposRequeridos.push('Resumen');
      if (!this.libroForm.get('editorial')?.valid) camposRequeridos.push('Editorial');
      if (!this.libroForm.get('isbn')?.valid) camposRequeridos.push('ISBN');
      if (!this.libroForm.get('numeroPaginas')?.valid) camposRequeridos.push('Número de páginas');
      if (!this.libroForm.get('edicion')?.valid) camposRequeridos.push('Edición');
      if (!this.libroForm.get('areaInvestigacion')?.valid) camposRequeridos.push('Área de investigación');
      
      this.error = `Complete los siguientes campos requeridos: ${camposRequeridos.join(', ')}`;
      
      if (!this.autorPrincipalId) {
        this.error += '. No se pudo obtener la información del usuario.';
      }
    }
  }

  volver() {
    this.router.navigate(['/publicaciones']);
  }
}