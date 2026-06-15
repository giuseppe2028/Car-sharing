export class BillingAddress {
    address: string;
    zipCode: string;
    country: string;

    constructor(address: string, zipCode: string, country: string) {
        this.address = address;
        this.zipCode = zipCode;
        this.country = country;
    }
}
